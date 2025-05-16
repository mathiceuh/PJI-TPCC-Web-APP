package com.oltpbenchmark.exceptions;

import java.io.Serial;

/**
 * Thrown from a Procedure to indicate to the Worker
 * that something go wrong in the procedure execution.
 */
public class ProcedureException extends RuntimeException {
    @Serial
    private static final long serialVersionUID = -1L;
    /**
     * Default Constructor
     *
     * @param msg
     * @param ex
     */
    public ProcedureException(String msg, Throwable ex) {
        super(msg, ex);
    }

    /**
     * Constructs a new ProcedureException
     * with the specified detail message.
     */
    public ProcedureException(String msg) {
        this(msg, null);
    }
}