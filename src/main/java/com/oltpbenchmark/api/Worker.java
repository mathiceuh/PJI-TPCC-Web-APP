/*
 * Copyright 2020 by OLTPBenchmark Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */
// Modified and licensed under BSD 3-Clause License
// Copyright (c) 2024, Anonymous Peer Review All rights reserved.

package com.oltpbenchmark.api;
import static com.oltpbenchmark.types.State.MEASURE;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.http.HttpClient;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

import com.oltpbenchmark.exceptions.UnprocessableNewOrderException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.oltpbenchmark.LatencyRecord;
import com.oltpbenchmark.Phase;
import com.oltpbenchmark.SubmittedProcedure;
import com.oltpbenchmark.WorkloadConfiguration;
import com.oltpbenchmark.WorkloadState;
import com.oltpbenchmark.exceptions.ProcedureException;
import com.oltpbenchmark.types.DatabaseType;
import com.oltpbenchmark.types.State;
import com.oltpbenchmark.types.TransactionStatus;
import com.oltpbenchmark.util.Histogram;

import jakarta.persistence.PersistenceException;

public abstract class Worker<T extends BenchmarkModule> implements Runnable {
    private static final Logger LOG = LoggerFactory.getLogger(Worker.class);

    private static final Logger ABORT_LOG = LoggerFactory.getLogger("com.oltpbenchmark.api.ABORT_LOG");

    private WorkloadState workloadState;

    private LatencyRecord latencies;

    private final Statement currStatement;

    // Interval requests used by the monitor
    private final AtomicInteger intervalRequests = new AtomicInteger(0);

    private final int id;

    private final T benchmark;

    private HttpClient httpClient;

    protected final WorkloadConfiguration configuration;

    protected final TransactionTypes transactionTypes;

    protected final Map<TransactionType, Procedure> procedures = new HashMap<>();

    protected final Map<String, Procedure> name_procedures = new HashMap<>();

    protected final Map<Class<? extends Procedure>, Procedure> class_procedures = new HashMap<>();

    private final Histogram<TransactionType> txnUnknown = new Histogram<>();

    private final Histogram<TransactionType> txnSuccess = new Histogram<>();

    private final Histogram<TransactionType> txnAbort = new Histogram<>();

    private final Histogram<TransactionType> txnRetry = new Histogram<>();

    private final Histogram<TransactionType> txnErrors = new Histogram<>();

    private final Histogram<TransactionType> txtRetryDifferent = new Histogram<>();

    private boolean seenDone = false;

    public Worker(T benchmark, int id) {
        this.id = id;
        this.benchmark = benchmark;
        this.configuration = this.benchmark.getWorkloadConfiguration();
        this.workloadState = this.configuration.getWorkloadState();
        this.currStatement = null;
        this.transactionTypes = this.configuration.getTransTypes();

        if (!this.configuration.getNewConnectionPerTxn()) {
            this.httpClient = HttpClient.newHttpClient();
        }

        // Generate all the Procedures that we're going to need
        this.procedures.putAll(this.benchmark.getProcedures());
        for (Entry<TransactionType, Procedure> e : this.procedures.entrySet()) {
            Procedure proc = e.getValue();
            this.name_procedures.put(e.getKey().getName(), proc);
            this.class_procedures.put(proc.getClass(), proc);
        }
    }

    /**
     * Get the BenchmarkModule managing this Worker
     */
    public final T getBenchmark() {
        return (this.benchmark);
    }

    /**
     * Get the unique thread id for this worker
     */
    public final int getId() {
        return this.id;
    }

    @Override
    public String toString() {
        return String.format("%s<%03d>", this.getClass().getSimpleName(), this.getId());
    }

    public final WorkloadConfiguration getWorkloadConfiguration() {
        return (this.benchmark.getWorkloadConfiguration());
    }

    public final Random rng() {
        return (this.benchmark.rng());
    }

    public final int getRequests() {
        return latencies.size();
    }

    public final int getAndResetIntervalRequests() {
        return intervalRequests.getAndSet(0);
    }

    public final Iterable<LatencyRecord.Sample> getLatencyRecords() {
        return latencies;
    }

    public final Procedure getProcedure(TransactionType type) {
        return (this.procedures.get(type));
    }

    @Deprecated
    public final Procedure getProcedure(String name) {
        return (this.name_procedures.get(name));
    }

    @SuppressWarnings("unchecked")
    public final <P extends Procedure> P getProcedure(Class<P> procClass) {
        return (P) (this.class_procedures.get(procClass));
    }

    public final Histogram<TransactionType> getTransactionSuccessHistogram() {
        return (this.txnSuccess);
    }

    public final Histogram<TransactionType> getTransactionUnknownHistogram() {
        return (this.txnUnknown);
    }

    public final Histogram<TransactionType> getTransactionRetryHistogram() {
        return (this.txnRetry);
    }

    public final Histogram<TransactionType> getTransactionAbortHistogram() {
        return (this.txnAbort);
    }

    public final Histogram<TransactionType> getTransactionErrorHistogram() {
        return (this.txnErrors);
    }

    public final Histogram<TransactionType> getTransactionRetryDifferentHistogram() {
        return (this.txtRetryDifferent);
    }

    /**
     * Stop executing the current statement.
     */
    synchronized public void cancelStatement() {
        try {
            if (this.currStatement != null) {
                this.currStatement.cancel();
            }
        } catch (SQLException e) {
            LOG.error("Failed to cancel statement: {}", e.getMessage());
        }
    }

    @Override
    public final void run() {
        Thread t = Thread.currentThread();
        t.setName(this.toString());

        // In case of reuse reset the measurements
        latencies = new LatencyRecord(workloadState.getTestStartNs());

        // Invoke initialize callback
        try {
            this.initialize();
        } catch (Throwable ex) {
            throw new RuntimeException("Unexpected error when initializing " + this, ex);
        }

        // wait for start
        workloadState.blockForStart();

        while (true) {

            // PART 1: Init and check if done

            State preState = workloadState.getGlobalState();

            // Do nothing
            if (preState == State.DONE) {
                if (!seenDone) {
                    // This is the first time we have observed that the
                    // test is done notify the global test state, then
                    // continue applying load
                    seenDone = true;
                    workloadState.signalDone();
                    break;
                }
            }

            // PART 2: Wait for work

            // Sleep if there's nothing to do.
            workloadState.stayAwake();

            Phase prePhase = workloadState.getCurrentPhase();
            if (prePhase == null) {
                continue;
            }

            // Grab some work and update the state, in case it changed while we
            // waited.

            SubmittedProcedure pieceOfWork = workloadState.fetchWork();

            prePhase = workloadState.getCurrentPhase();
            if (prePhase == null) {
                continue;
            }

            preState = workloadState.getGlobalState();

            switch (preState) {
                case DONE, EXIT, LATENCY_COMPLETE -> {
                    // Once a latency run is complete, we wait until the next
                    // phase or until DONE.
                    LOG.warn("preState is {}? will continue...", preState);
                    continue;
                }
                case WARMUP -> {
                    // Since the default value of BenchmarkState is State.WARMUP
                    // and the transition from the warmup to the measurement state
                    // occurs by side effect (ThreadBench), it would be possible,
                    // without this condition,
                    // to still execute transactions for the warmup state
                    // even when the warmup time is set to 0.
                    // By continuing the loop, the call to doWork is skipped, thus avoiding this race condition.
                    if(prePhase.getWarmupTime() == 0)
                        continue;
                }
                default -> {
                }
                // Do nothing
            }

            // PART 3: Execute work

            TransactionType transactionType = getTransactionType(pieceOfWork, prePhase, preState, workloadState);

            if (!transactionType.equals(TransactionType.INVALID)) {

                // TODO: Measuring latency when not rate limited is ... a little
                // weird because if you add more simultaneous clients, you will
                // increase latency (queue delay) but we do this anyway since it is
                // useful sometimes

                // Wait before transaction if specified
                long preExecutionWaitInMillis = getPreExecutionWaitInMillis(transactionType);

                if (preExecutionWaitInMillis > 0) {
                    try {
                        LOG.debug("{} will sleep for {} ms before executing", transactionType.getName(), preExecutionWaitInMillis);

                        Thread.sleep(preExecutionWaitInMillis);
                    } catch (InterruptedException e) {
                        LOG.error("Pre-execution sleep interrupted", e);
                    }
                }

                long start = System.nanoTime();

                TransactionStatus transactionStatus = doWork(configuration.getDatabaseType(), transactionType);

                long end = System.nanoTime();

                // PART 4: Record results

                State postState = workloadState.getGlobalState();

                switch (postState) {
                    case MEASURE:
                        // Non-serial measurement. Only measure if the state both
                        // before and after was MEASURE, and the phase hasn't
                        // changed, otherwise we're recording results for a query
                        // that either started during the warmup phase or ended
                        // after the timer went off.
                        Phase postPhase = workloadState.getCurrentPhase();

                        if (postPhase == null) {
                            // Need a null check on postPhase since current phase being null is used in WorkloadState
                            // and ThreadBench as the indication that the benchmark is over. However, there's a race
                            // condition with postState not being changed from MEASURE to DONE yet, so we entered the
                            // switch. In this scenario, just break from the switch.
                            break;
                        }
                        if (preState == MEASURE && postPhase.getId() == prePhase.getId()) {
                            // The previous phase is used because the transaction started in this phase
                            latencies.addLatency(transactionType.getId(), start, end, this.id, prePhase.getId(), transactionStatus);
                            intervalRequests.incrementAndGet();
                        }
                        if (prePhase.isLatencyRun()) {
                            workloadState.startColdQuery();
                        }
                        break;
                    case COLD_QUERY:
                        // No recording for cold runs, but next time we will since
                        // it'll be a hot run.
                        if (preState == State.COLD_QUERY) {
                            workloadState.startHotQuery();
                        }
                        break;
                    case DONE:
                        // If the previous state was MEASURE and the timer went off, the state has become DONE.
                        // The last transaction that started when the state was MEASURE should be counted.
                        if (preState == MEASURE) {
                            // The previous phase is used because the transaction started in this phase
                            latencies.addLatency(transactionType.getId(), start, end, this.id, prePhase.getId(), transactionStatus);
                            intervalRequests.incrementAndGet();
                        }
                        break;
                    default:
                        // Do nothing
                }


                // wait after transaction if specified
                long postExecutionWaitInMillis = getPostExecutionWaitInMillis(transactionType);

                if (postExecutionWaitInMillis > 0) {
                    try {
                        LOG.debug("{} will sleep for {} ms after executing", transactionType.getName(), postExecutionWaitInMillis);

                        Thread.sleep(postExecutionWaitInMillis);
                    } catch (InterruptedException e) {
                        LOG.error("Post-execution sleep interrupted", e);
                    }
                }
            }

            workloadState.finishedWork();
        }

        LOG.debug("worker calling teardown");

        tearDown();
    }

    private TransactionType getTransactionType(SubmittedProcedure pieceOfWork, Phase phase, State state, WorkloadState workloadState) {
        TransactionType type = TransactionType.INVALID;

        try {
            type = transactionTypes.getType(pieceOfWork.getType());
        } catch (IndexOutOfBoundsException e) {
            if (phase.isThroughputRun()) {
                LOG.error("Thread tried executing disabled phase!");
                throw e;
            }
            if (phase.getId() == workloadState.getCurrentPhase().getId()) {
                switch (state) {
                    case WARMUP -> {
                        // Don't quit yet: we haven't even begun!
                        LOG.info("[Serial] Resetting serial for phase.");
                        phase.resetSerial();
                    }
                    case COLD_QUERY, MEASURE -> {
                        // The serial phase is over. Finish the run early.
                        LOG.info("[Serial] Updating workload state to {}.", State.LATENCY_COMPLETE);
                        workloadState.signalLatencyComplete();
                    }
                    default -> throw e;
                }
            }
        }

        return type;
    }

    /**
     * Called in a loop in the thread to exercise the system under test. Each
     * implementing worker should return the TransactionType handle that was
     * executed.
     *
     * @param databaseType TODO
     * @param transactionType TODO
     */
    protected final TransactionStatus doWork(DatabaseType databaseType, TransactionType transactionType) {
        if (this.workloadState.getGlobalState() != State.DONE){
            TransactionStatus status = TransactionStatus.UNKNOWN;

            try {
                if(this.httpClient == null) {
                    this.httpClient = HttpClient.newHttpClient();
                }
            }
            catch (UncheckedIOException ex){
                // Catching runtime exceptions here means that the program is not interrupted
                // when http client can't be created.
                this.tearDown();
                return status;
            }

            try {

                if (LOG.isDebugEnabled()) {
                    LOG.debug(String.format("%s %s attempting...", this, transactionType));
                }

                status = this.executeWork(this.httpClient, transactionType);

                if (LOG.isDebugEnabled()) {
                    LOG.debug(String.format("%s %s completed with status [%s]...", this, transactionType, status.name()));
                }

                if (LOG.isDebugEnabled()) {
                    LOG.debug(String.format("%s %s committing...", this, transactionType));
                }
            }
            catch (UnprocessableNewOrderException ex) {
                ABORT_LOG.debug(String.format("%s Aborted", transactionType), ex);
                status = TransactionStatus.USER_ABORTED;
            }
            catch (RuntimeException | IOException | InterruptedException ex) {
                // Catching runtime exceptions here also means that the program is not interrupted
                // when a procedure fails.
                LOG.warn(String.format("[%s] occurred during [%s] and will not be retried...", ex.getClass().getSimpleName(), transactionType), ex);
                status = TransactionStatus.ERROR;
            }
            finally {
                if (this.configuration.getNewConnectionPerTxn() && this.httpClient != null) {
                    this.httpClient.close();
                    this.httpClient = null;
                }
                switch (status) {
                    case UNKNOWN -> this.txnUnknown.put(transactionType);
                    case SUCCESS -> this.txnSuccess.put(transactionType);
                    case USER_ABORTED -> this.txnAbort.put(transactionType);
                    case RETRY -> this.txnRetry.put(transactionType);
                    case RETRY_DIFFERENT -> this.txtRetryDifferent.put(transactionType);
                    case ERROR -> this.txnErrors.put(transactionType);
                }
            }
            return status;
        }
        return TransactionStatus.ERROR;
    }

    /**
     * Optional callback that can be used to initialize the Worker right before
     * the benchmark execution begins
     */
    protected void initialize() {
        // The default is to do nothing
    }

    /**
     * Invoke a single transaction for the given TransactionType
     *
     * @param httpClient    TODO
     * @param txnType TODO
     * @return TODO
     * @throws UnprocessableNewOrderException TODO
     */
    protected abstract TransactionStatus executeWork(HttpClient httpClient, TransactionType txnType) throws PersistenceException, ProcedureException, IOException, InterruptedException;

    /**
     * Called at the end of the test to do any clean up that may be required.
     * This is called 2 times: one by this Worker and one by the ThreadBench
     */
    public void tearDown() {
        if (!this.configuration.getNewConnectionPerTxn() && this.httpClient != null) {
            this.httpClient.close();
        }
    }

    public void initializeState() {
        this.workloadState = this.configuration.getWorkloadState();
    }

    protected long getPreExecutionWaitInMillis(TransactionType type) {
        return 0;
    }

    protected long getPostExecutionWaitInMillis(TransactionType type) {
        return 0;
    }
}