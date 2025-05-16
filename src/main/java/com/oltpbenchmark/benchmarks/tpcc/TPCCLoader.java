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

package com.oltpbenchmark.benchmarks.tpcc;

import com.oltpbenchmark.api.Loader;
import com.oltpbenchmark.api.LoaderThread;
import com.oltpbenchmark.benchmarks.tpcc.model.entities.*;
import com.oltpbenchmark.catalog.Table;
import com.oltpbenchmark.util.SQLUtil;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.concurrent.CountDownLatch;

/**
 * TPC-C Benchmark Loader
 */
public class TPCCLoader extends Loader<TPCCBenchmark> {

    private static final int FIRST_UNPROCESSED_O_ID = 2101;

    private final long numWarehouses;

    public TPCCLoader(TPCCBenchmark benchmark) {
        super(benchmark);
        numWarehouses = Math.max(Math.round(TPCCConfig.configWhseCount * this.scaleFactor), 1);
    }

    @Override
    public List<LoaderThread> createLoaderThreads() {
        List<LoaderThread> threads = new ArrayList<>();
        final CountDownLatch itemLatch = new CountDownLatch(1);

        // ITEM
        // This will be invoked first and executed in a single thread.
        threads.add(new LoaderThread(this.benchmark) {
            @Override
            public void load(Connection conn) {
                loadItems(conn, TPCCConfig.configItemCount);
            }

            @Override
            public void afterLoad() {
                itemLatch.countDown();
            }
        });

        // WAREHOUSES
        // We use a separate thread per warehouse. Each thread will load
        // all of the tables that depend on that warehouse. They all have
        // to wait until the ITEM table is loaded first though.
        for (int w = 1; w <= numWarehouses; w++) {
            final int w_id = w;
            LoaderThread t = new LoaderThread(this.benchmark) {
                @Override
                public void load(Connection conn) {

                    if (LOG.isDebugEnabled()) {
                        LOG.debug("Starting to load WAREHOUSE {}", w_id);
                    }
                    // WAREHOUSE
                    loadWarehouse(conn, w_id);

                    if (LOG.isDebugEnabled()) {
                        LOG.debug("Starting to load STOCK {}", w_id);
                    }
                    // STOCK
                    loadStock(conn, w_id, TPCCConfig.configItemCount);

                    if (LOG.isDebugEnabled()) {
                        LOG.debug("Starting to load DISTRICT {}", w_id);
                    }
                    // DISTRICT
                    loadDistricts(conn, w_id, TPCCConfig.configDistPerWhse);

                    if (LOG.isDebugEnabled()) {
                        LOG.debug("Starting to load CUSTOMER {}", w_id);
                    }
                    // CUSTOMER
                    loadCustomers(conn, w_id, TPCCConfig.configDistPerWhse, TPCCConfig.configCustPerDist);

                    if (LOG.isDebugEnabled()) {
                        LOG.debug("Starting to load CUSTOMER HISTORY {}", w_id);
                    }
                    // CUSTOMER HISTORY
                    loadCustomerHistory(conn, w_id, TPCCConfig.configDistPerWhse, TPCCConfig.configCustPerDist);

                    if (LOG.isDebugEnabled()) {
                        LOG.debug("Starting to load ORDERS {}", w_id);
                    }
                    // ORDERS
                    loadOpenOrders(conn, w_id, TPCCConfig.configDistPerWhse, TPCCConfig.configCustPerDist);

                    if (LOG.isDebugEnabled()) {
                        LOG.debug("Starting to load NEW ORDERS {}", w_id);
                    }
                    // NEW ORDERS
                    loadNewOrders(conn, w_id, TPCCConfig.configDistPerWhse, TPCCConfig.configCustPerDist);

                    if (LOG.isDebugEnabled()) {
                        LOG.debug("Starting to load ORDER LINES {}", w_id);
                    }
                    // ORDER LINES
                    loadOrderLines(conn, w_id, TPCCConfig.configDistPerWhse, TPCCConfig.configCustPerDist);

                }

                @Override
                public void beforeLoad() {

                    // Make sure that we load the ITEM table first

                    try {
                        itemLatch.await();
                    } catch (InterruptedException ex) {
                        throw new RuntimeException(ex);
                    }
                }
            };
            threads.add(t);
        }
        return (threads);
    }

    private PreparedStatement getInsertStatement(Connection conn, String tableName) throws SQLException {
        Table catalog_tbl = benchmark.getCatalog().getTable(tableName);
        String sql = SQLUtil.getInsertSQL(catalog_tbl, this.getDatabaseType());
        return conn.prepareStatement(sql);
    }


    protected void loadItems(Connection conn, int itemCount) {
        try (PreparedStatement itemPrepStmt = getInsertStatement(conn, TPCCConstants.TABLENAME_ITEM)) {
            int batchSize = 0;
            for (int i = 1; i <= itemCount; i++) {
                Item item = new Item(i);
                item.setI_name(TPCCUtil.randomStr(TPCCUtil.randomNumber(14, 24, benchmark.rng())));
                item.setI_price(new BigDecimal(Double.toString(TPCCUtil.randomNumber(100, 10000, benchmark.rng()) / 100.0)));
                // i_data
                int randPct = TPCCUtil.randomNumber(1, 100, benchmark.rng());
                int len = TPCCUtil.randomNumber(26, 50, benchmark.rng());
                if (randPct > 10) {
                    // 90% of time i_data isa random string of length [26 .. 50]
                    item.setI_data(TPCCUtil.randomStr(len));
                } else {
                    // 10% of time i_data has "ORIGINAL" crammed somewhere in
                    // middle
                    int startORIGINAL = TPCCUtil.randomNumber(2, (len - 8), benchmark.rng());
                    item.setI_data(TPCCUtil.randomStr(startORIGINAL - 1) + "ORIGINAL" + TPCCUtil.randomStr(len - startORIGINAL - 9));
                }
                item.setI_im_id(TPCCUtil.randomNumber(1, 10000, benchmark.rng()));

                int idx = 1;
                if(item.getId() == null){
                    throw new NullPointerException("Item id is null");
                }
                else{
                    itemPrepStmt.setLong(idx++, item.getId());
                }
                itemPrepStmt.setString(idx++, item.getI_name());
                itemPrepStmt.setDouble(idx++, item.getI_price().doubleValue());
                itemPrepStmt.setString(idx++, item.getI_data());
                itemPrepStmt.setLong(idx, item.getI_im_id());
                itemPrepStmt.addBatch();
                batchSize++;
                if (batchSize == workConf.getBatchSize()) {
                    itemPrepStmt.executeBatch();
                    itemPrepStmt.clearBatch();
                    batchSize = 0;
                }
            }
            if (batchSize > 0) {
                itemPrepStmt.executeBatch();
                itemPrepStmt.clearBatch();
            }
        } catch (SQLException se) {
            LOG.error(se.getMessage());
        }
    }


    protected void loadWarehouse(Connection conn, int w_id) {
        try (PreparedStatement whsePrepStmt = getInsertStatement(conn, TPCCConstants.TABLENAME_WAREHOUSE)) {
            Warehouse warehouse = new Warehouse(w_id);
            warehouse.setW_ytd(new BigDecimal(Float.toString(300000f)));
            // random within [0.0000 .. 0.2000]
            warehouse.setW_tax((TPCCUtil.randomNumber(0, 2000, benchmark.rng())) / 10000.0);
            warehouse.setW_name(TPCCUtil.randomStr(TPCCUtil.randomNumber(6, 10, benchmark.rng())));
            warehouse.setW_street_1(TPCCUtil.randomStr(TPCCUtil.randomNumber(10, 20, benchmark.rng())));
            warehouse.setW_street_2(TPCCUtil.randomStr(TPCCUtil.randomNumber(10, 20, benchmark.rng())));
            warehouse.setW_city(TPCCUtil.randomStr(TPCCUtil.randomNumber(10, 20, benchmark.rng())));
            warehouse.setW_state(TPCCUtil.randomStr(3).toUpperCase());
            warehouse.setW_zip("123456789");

            int idx = 1;
            if(warehouse.getId() == null){
                throw new NullPointerException("Warehouse id is null");
            }
            else{
                whsePrepStmt.setLong(idx++, warehouse.getId());
            }
            whsePrepStmt.setDouble(idx++, warehouse.getW_ytd().doubleValue());
            whsePrepStmt.setDouble(idx++, warehouse.getW_tax());
            whsePrepStmt.setString(idx++, warehouse.getW_name());
            whsePrepStmt.setString(idx++, warehouse.getW_street_1());
            whsePrepStmt.setString(idx++, warehouse.getW_street_2());
            whsePrepStmt.setString(idx++, warehouse.getW_city());
            whsePrepStmt.setString(idx++, warehouse.getW_state());
            whsePrepStmt.setString(idx, warehouse.getW_zip());
            whsePrepStmt.execute();
        } catch (SQLException se) {
            LOG.error(se.getMessage());
        }
    }

    protected void loadStock(Connection conn, int w_id, int numItems) {
        int k = 0;
        try (PreparedStatement stockPreparedStatement = getInsertStatement(conn, TPCCConstants.TABLENAME_STOCK)) {
            for (int i = 1; i <= numItems; i++) {
                Stock stock = new Stock(new Warehouse(w_id),new Item(i));
                stock.setS_quantity(TPCCUtil.randomNumber(10, 100, benchmark.rng()));
                stock.setS_ytd(new BigDecimal(Float.toString(0f)));
                stock.setS_order_cnt(0);
                stock.setS_remote_cnt(0);
                // s_data
                int randPct = TPCCUtil.randomNumber(1, 100, benchmark.rng());
                int len = TPCCUtil.randomNumber(26, 50, benchmark.rng());
                if (randPct > 10) {
                    // 90% of time i_data isa random string of length [26 ..
                    // 50]
                    stock.setS_data(TPCCUtil.randomStr(len));
                } else {
                    // 10% of time i_data has "ORIGINAL" crammed somewhere
                    // in middle
                    int startORIGINAL = TPCCUtil.randomNumber(2, (len - 8), benchmark.rng());
                    stock.setS_data(TPCCUtil.randomStr(startORIGINAL - 1) + "ORIGINAL" + TPCCUtil.randomStr(len - startORIGINAL - 9));
                }

                int idx = 1;
                if(stock.getId() == null){
                    throw new NullPointerException("Stock id is null");
                }
                else{
                    if(stock.getId().getS_w_id() == null){
                        throw new NullPointerException("Warehouse id of stock is null");
                    }
                    else {
                        stockPreparedStatement.setLong(idx++, stock.getId().getS_w_id());
                    }
                    if(stock.getId().getS_i_id() == null){
                        throw new NullPointerException("Item id of stock is null");
                    }
                    else {
                        stockPreparedStatement.setLong(idx++, stock.getId().getS_i_id());
                    }
                }
                stockPreparedStatement.setLong(idx++, stock.getS_quantity());
                stockPreparedStatement.setDouble(idx++, stock.getS_ytd().floatValue());
                stockPreparedStatement.setLong(idx++, stock.getS_order_cnt());
                stockPreparedStatement.setLong(idx++, stock.getS_remote_cnt());
                stockPreparedStatement.setString(idx++, stock.getS_data());
                stockPreparedStatement.setString(idx++, TPCCUtil.randomStr(24));
                stockPreparedStatement.setString(idx++, TPCCUtil.randomStr(24));
                stockPreparedStatement.setString(idx++, TPCCUtil.randomStr(24));
                stockPreparedStatement.setString(idx++, TPCCUtil.randomStr(24));
                stockPreparedStatement.setString(idx++, TPCCUtil.randomStr(24));
                stockPreparedStatement.setString(idx++, TPCCUtil.randomStr(24));
                stockPreparedStatement.setString(idx++, TPCCUtil.randomStr(24));
                stockPreparedStatement.setString(idx++, TPCCUtil.randomStr(24));
                stockPreparedStatement.setString(idx++, TPCCUtil.randomStr(24));
                stockPreparedStatement.setString(idx, TPCCUtil.randomStr(24));
                stockPreparedStatement.addBatch();
                k++;
                if (k != 0 && (k % workConf.getBatchSize()) == 0) {
                    stockPreparedStatement.executeBatch();
                    stockPreparedStatement.clearBatch();
                }
            }
            stockPreparedStatement.executeBatch();
            stockPreparedStatement.clearBatch();
        } catch (SQLException se) {
            LOG.error(se.getMessage());
        }
    }

    protected void loadDistricts(Connection conn, int w_id, int districtsPerWarehouse) {
        try (PreparedStatement distPrepStmt = getInsertStatement(conn, TPCCConstants.TABLENAME_DISTRICT)) {
            for (int d = 1; d <= districtsPerWarehouse; d++) {
                District district = new District(new Warehouse(w_id),d);
                district.setD_ytd(new BigDecimal(Float.toString(30000f)));
                // random within [0.0000 .. 0.2000]
                district.setD_tax((float) ((TPCCUtil.randomNumber(0, 2000, benchmark.rng())) / 10000.0));
                district.setD_next_o_id(TPCCConfig.configCustPerDist + 1);
                district.setD_name(TPCCUtil.randomStr(TPCCUtil.randomNumber(6, 10, benchmark.rng())));
                district.setD_street_1(TPCCUtil.randomStr(TPCCUtil.randomNumber(10, 20, benchmark.rng())));
                district.setD_street_2(TPCCUtil.randomStr(TPCCUtil.randomNumber(10, 20, benchmark.rng())));
                district.setD_city(TPCCUtil.randomStr(TPCCUtil.randomNumber(10, 20, benchmark.rng())));
                district.setD_state(TPCCUtil.randomStr(3).toUpperCase());
                district.setD_zip("123456789");

                int idx = 1;
                if(district.getId() == null){
                    throw new NullPointerException("District id is null");
                }
                else{
                    if(district.getId().getD_w_id() == null){
                        throw new NullPointerException("Warehouse id of district is null");
                    }
                    else {
                        distPrepStmt.setLong(idx++, district.getId().getD_w_id());
                    }
                    if(district.getId().getD_id() == null){
                        throw new NullPointerException("District specific id of district is null");
                    }
                    else {
                        distPrepStmt.setLong(idx++, district.getId().getD_id());
                    }
                }
                distPrepStmt.setDouble(idx++, district.getD_ytd().doubleValue());
                distPrepStmt.setDouble(idx++, district.getD_tax());
                distPrepStmt.setLong(idx++, district.getD_next_o_id());
                distPrepStmt.setString(idx++, district.getD_name());
                distPrepStmt.setString(idx++, district.getD_street_1());
                distPrepStmt.setString(idx++, district.getD_street_2());
                distPrepStmt.setString(idx++, district.getD_city());
                distPrepStmt.setString(idx++, district.getD_state());
                distPrepStmt.setString(idx, district.getD_zip());
                distPrepStmt.executeUpdate();
            }
        } catch (SQLException se) {
            LOG.error(se.getMessage());
        }
    }

    protected void loadCustomers(Connection conn, int w_id, int districtsPerWarehouse, int customersPerDistrict) {
        int k = 0;
        try (PreparedStatement custPrepStmt = getInsertStatement(conn, TPCCConstants.TABLENAME_CUSTOMER)) {
            for (int d = 1; d <= districtsPerWarehouse; d++) {
                for (int c = 1; c <= customersPerDistrict; c++) {
                    Timestamp sysdate = new Timestamp(System.currentTimeMillis());
                    Customer customer = new Customer(c,new District(new Warehouse(w_id),d));
                    // discount is random between [0.0000 ... 0.5000]
                    customer.setC_discount((float) (TPCCUtil.randomNumber(1, 5000, benchmark.rng()) / 10000.0));
                    if (TPCCUtil.randomNumber(1, 100, benchmark.rng()) <= 10) {
                        customer.setC_credit("BC"); // 10% Bad Credit
                    } else {
                        customer.setC_credit("GC"); // 90% Good Credit
                    }
                    if (c <= 1000) {
                        customer.setC_last(TPCCUtil.getLastName(c - 1));
                    } else {
                        customer.setC_last(TPCCUtil.getNonUniformRandomLastNameForLoad(benchmark.rng()));
                    }
                    customer.setC_first(TPCCUtil.randomStr(TPCCUtil.randomNumber(8, 16, benchmark.rng())));
                    customer.setC_credit_lim(new BigDecimal(Float.toString(50000f)));
                    customer.setC_balance(new BigDecimal(Float.toString(-10f)));
                    customer.setC_ytd_payment(new BigDecimal(Float.toString(10f)));
                    customer.setC_payment_cnt(1);
                    customer.setC_delivery_cnt(0);
                    customer.setC_street_1(TPCCUtil.randomStr(TPCCUtil.randomNumber(10, 20, benchmark.rng())));
                    customer.setC_street_2(TPCCUtil.randomStr(TPCCUtil.randomNumber(10, 20, benchmark.rng())));
                    customer.setC_city(TPCCUtil.randomStr(TPCCUtil.randomNumber(10, 20, benchmark.rng())));
                    customer.setC_state(TPCCUtil.randomStr(3).toUpperCase());
                    // TPC-C 4.3.2.7: 4 random digits + "11111"
                    customer.setC_zip(TPCCUtil.randomNStr(4) + "11111");
                    customer.setC_phone(TPCCUtil.randomNStr(16));
                    customer.setC_since(sysdate);
                    customer.setC_middle("OE");
                    customer.setC_data(TPCCUtil.randomStr(TPCCUtil.randomNumber(300, 500, benchmark.rng())));

                    int idx = 1;
                    if(customer.getId() == null){
                        throw new NullPointerException("Customer id is null");
                    }
                    else{
                        if(customer.getId().getDistrictPK() == null){
                            throw new NullPointerException("District id of customer is null");
                        }
                        else {
                            if(customer.getId().getDistrictPK().getD_w_id() == null){
                                throw new NullPointerException("Warehouse id of customer's district is null");
                            }
                            else {
                                custPrepStmt.setLong(idx++, customer.getId().getDistrictPK().getD_w_id());
                            }
                            if(customer.getId().getDistrictPK().getD_id() == null){
                                throw new NullPointerException("District id of customer's district is null");
                            }
                            else {
                                custPrepStmt.setLong(idx++, customer.getId().getDistrictPK().getD_id());
                            }
                        }
                        if(customer.getId().getC_id() == null){
                            throw new NullPointerException("Customer specific id of customer is null");
                        }
                        else {
                            custPrepStmt.setLong(idx++, customer.getId().getC_id());
                        }
                    }
                    custPrepStmt.setDouble(idx++, customer.getC_discount());
                    custPrepStmt.setString(idx++, customer.getC_credit());
                    custPrepStmt.setString(idx++, customer.getC_last());
                    custPrepStmt.setString(idx++, customer.getC_first());
                    custPrepStmt.setDouble(idx++, customer.getC_credit_lim().doubleValue());
                    custPrepStmt.setDouble(idx++, customer.getC_balance().doubleValue());
                    custPrepStmt.setDouble(idx++, customer.getC_ytd_payment().doubleValue());
                    custPrepStmt.setLong(idx++, customer.getC_payment_cnt());
                    custPrepStmt.setLong(idx++, customer.getC_delivery_cnt());
                    custPrepStmt.setString(idx++, customer.getC_street_1());
                    custPrepStmt.setString(idx++, customer.getC_street_2());
                    custPrepStmt.setString(idx++, customer.getC_city());
                    custPrepStmt.setString(idx++, customer.getC_state());
                    custPrepStmt.setString(idx++, customer.getC_zip());
                    custPrepStmt.setString(idx++, customer.getC_phone());
                    custPrepStmt.setTimestamp(idx++, customer.getC_since());
                    custPrepStmt.setString(idx++, customer.getC_middle());
                    custPrepStmt.setString(idx, customer.getC_data());
                    custPrepStmt.addBatch();
                    k++;
                    if (k != 0 && (k % workConf.getBatchSize()) == 0) {
                        custPrepStmt.executeBatch();
                        custPrepStmt.clearBatch();
                    }
                }
            }
            custPrepStmt.executeBatch();
            custPrepStmt.clearBatch();
        } catch (SQLException se) {
            LOG.error(se.getMessage());
        }
    }

    protected void loadCustomerHistory(Connection conn, int w_id, int districtsPerWarehouse, int customersPerDistrict) {
        int k = 0;
        try (PreparedStatement histPrepStmt = getInsertStatement(conn, TPCCConstants.TABLENAME_HISTORY)) {
            for (int d = 1; d <= districtsPerWarehouse; d++) {
                for (int c = 1; c <= customersPerDistrict; c++) {
                    Timestamp sysdate = new Timestamp(System.currentTimeMillis());
                    History history = new History(new Customer(c,new District(new Warehouse(w_id),d)),sysdate,TPCCUtil.randomStr(TPCCUtil.randomNumber(10, 24, benchmark.rng())));
                    history.setDistrict(new District(new Warehouse(w_id),d));
                    history.setH_amount(new BigDecimal(Float.toString(10f)));

                    int idx = 1;
                    if(history.getId() == null){
                        throw new NullPointerException("History id is null");
                    }
                    else{
                        if(history.getId().getCustomerPK() == null){
                            throw new NullPointerException("Customer id of history is null");
                        }
                        else {
                            if(history.getId().getCustomerPK().getC_id() == null){
                                throw new NullPointerException("Customer specific id of history customer is null");
                            }
                            else {
                                histPrepStmt.setInt(idx++, history.getId().getCustomerPK().getC_id());
                            }
                            if(history.getId().getCustomerPK().getDistrictPK() == null ){
                                throw new NullPointerException("Customer's district id of history customer is null");
                            }
                            else {
                                if(history.getId().getCustomerPK().getDistrictPK().getD_id() == null){
                                    throw new NullPointerException("Customer's district specific id of history customer is null");
                                }
                                else {
                                    histPrepStmt.setInt(idx++, history.getId().getCustomerPK().getDistrictPK().getD_id());
                                }
                                if(history.getId().getCustomerPK().getDistrictPK().getD_w_id() == null){
                                    throw new NullPointerException("Customer's district warehouse id of history customer is null");
                                }
                                else {
                                    histPrepStmt.setInt(idx++, history.getId().getCustomerPK().getDistrictPK().getD_w_id());
                                }
                            }
                        }
                    }
                    if(history.getDistrict() == null){
                        throw new NullPointerException("District associated to the history is null");
                    }
                    else {
                        if(history.getDistrict().getId() == null){
                            throw new NullPointerException("District id of history district is null");
                        }
                        else {
                            if(history.getDistrict().getId().getD_id() == null){
                                throw new NullPointerException("District specific id of history district is null");
                            }
                            else {
                                histPrepStmt.setInt(idx++, history.getDistrict().getId().getD_id());
                            }
                            if(history.getDistrict().getId().getD_w_id() == null){
                                throw new NullPointerException("Warehouse specific id of history district is null");
                            }
                            else {
                                histPrepStmt.setInt(idx++, history.getDistrict().getId().getD_w_id());
                            }
                        }
                    }
                    histPrepStmt.setTimestamp(idx++, history.getId().getH_date());
                    histPrepStmt.setDouble(idx++, history.getH_amount().doubleValue());
                    histPrepStmt.setString(idx, history.getId().getH_data());
                    histPrepStmt.addBatch();
                    k++;
                    if (k != 0 && (k % workConf.getBatchSize()) == 0) {
                        histPrepStmt.executeBatch();
                        histPrepStmt.clearBatch();
                    }
                }
            }
            histPrepStmt.executeBatch();
            histPrepStmt.clearBatch();
        } catch (SQLException se) {
            LOG.error(se.getMessage());
        }
    }

    protected void loadOpenOrders(Connection conn, int w_id, int districtsPerWarehouse, int customersPerDistrict) {
        int k = 0;
        try (PreparedStatement openOrderStatement = getInsertStatement(conn, TPCCConstants.TABLENAME_OPENORDER)) {
            for (int d = 1; d <= districtsPerWarehouse; d++) {
                // TPC-C 4.3.3.1: o_c_id must be a permutation of [1, 3000]
                int[] c_ids = new int[customersPerDistrict];
                for (int i = 0; i < customersPerDistrict; ++i) {
                    c_ids[i] = i + 1;
                }
                // Collections.shuffle exists, but there is no
                // Arrays.shuffle
                for (int i = 0; i < c_ids.length - 1; ++i) {
                    int remaining = c_ids.length - i - 1;
                    int swapIndex = benchmark.rng().nextInt(remaining) + i + 1;

                    int temp = c_ids[swapIndex];
                    c_ids[swapIndex] = c_ids[i];
                    c_ids[i] = temp;
                }
                for (int c = 1; c <= customersPerDistrict; c++) {
                    Oorder oorder = new Oorder(c,new Customer(c_ids[c - 1],new District(new Warehouse(w_id),d)));
                    // o_carrier_id is set *only* for orders with ids < 2101
                    // [4.3.3.1]
                    if(oorder.getId() == null){
                        throw new NullPointerException("Order id is null");
                    }
                    else {
                        if(oorder.getId().getO_id() == null){
                            throw new NullPointerException("Order specific id of order is null");
                        }
                        else{
                            if (oorder.getId().getO_id() < FIRST_UNPROCESSED_O_ID) {
                                oorder.setO_carrier_id(TPCCUtil.randomNumber(1, 10, benchmark.rng()));
                            } else {
                                oorder.setO_carrier_id(null);
                            }
                        }
                    }
                    oorder.setO_ol_cnt(getRandomCount(w_id, c, d));
                    oorder.setO_all_local(1);
                    oorder.setO_entry_d(new Timestamp(System.currentTimeMillis()));

                    int idx = 1;
                    if(oorder.getId() == null){
                        throw new NullPointerException("Order id is null");
                    }
                    else {
                        if(oorder.getId().getO_w_id() == null){
                            throw new NullPointerException("Warehouse id of order is null");
                        }
                        else {
                            openOrderStatement.setInt(idx++, oorder.getId().getO_w_id());
                        }
                        if(oorder.getId().getO_d_id() == null){
                            throw new NullPointerException("District id of order is null");
                        }
                        else {
                            openOrderStatement.setInt(idx++, oorder.getId().getO_d_id());
                        }
                        if(oorder.getId().getO_id() == null){
                            throw new NullPointerException("Order specific id of order is null");
                        }
                        else {
                            openOrderStatement.setInt(idx++, oorder.getId().getO_id());
                        }
                    }
                    if(oorder.getCustomer() == null){
                        throw new NullPointerException("Customer associated to the order is null");
                    }
                    else {
                        if(oorder.getCustomer().getId() == null){
                            throw new NullPointerException("Customer's id of order is null");
                        }
                        else {
                            if(oorder.getCustomer().getId().getC_id() == null){
                                throw new NullPointerException("Customer's specific id of order is null");
                            }
                            else {
                                openOrderStatement.setInt(idx++, oorder.getCustomer().getId().getC_id());
                            }
                        }
                    }
                    if (oorder.getO_carrier_id() != null) {
                        openOrderStatement.setInt(idx++, oorder.getO_carrier_id());
                    } else {
                        openOrderStatement.setNull(idx++, Types.INTEGER);
                    }
                    openOrderStatement.setInt(idx++, oorder.getO_ol_cnt());
                    openOrderStatement.setInt(idx++, oorder.getO_all_local());
                    openOrderStatement.setTimestamp(idx, oorder.getO_entry_d());
                    openOrderStatement.addBatch();
                    k++;
                    if (k != 0 && (k % workConf.getBatchSize()) == 0) {
                        openOrderStatement.executeBatch();
                        openOrderStatement.clearBatch();
                    }
                }
            }
            openOrderStatement.executeBatch();
            openOrderStatement.clearBatch();
        } catch (SQLException se) {
            LOG.error(se.getMessage(), se);
        }
    }

    private int getRandomCount(int w_id, int c, int d) {
        Random random = new Random(Objects.hash(w_id,c,d));
        return TPCCUtil.randomNumber(5, 15, random);
    }

    protected void loadNewOrders(Connection conn, int w_id, int districtsPerWarehouse, int customersPerDistrict) {
        int k = 0;
        try (PreparedStatement newOrderStatement = getInsertStatement(conn, TPCCConstants.TABLENAME_NEWORDER)) {
            for (int d = 1; d <= districtsPerWarehouse; d++) {
                for (int c = 1; c <= customersPerDistrict; c++) {
                    // 900 rows in the NEW-ORDER table corresponding to the last
                    // 900 rows in the ORDER table for that district (i.e.,
                    // with NO_O_ID between 2,101 and 3,000)
                    if (c >= FIRST_UNPROCESSED_O_ID) {
                        NewOrder new_order = new NewOrder(new Oorder(c,new Customer(c,new District(new Warehouse(w_id),d))));

                        int idx = 1;
                        if(new_order.getId() == null){
                            throw new NullPointerException("New-order id is null");
                        }
                        else {
                            if(new_order.getId().getO_w_id() == null){
                                throw new NullPointerException("Warehouse id of new-order is null");
                            }
                            else {
                                newOrderStatement.setInt(idx++, new_order.getId().getO_w_id());
                            }
                            if(new_order.getId().getO_d_id() == null){
                                throw new NullPointerException("District id of new-order is null");
                            }
                            else {
                                newOrderStatement.setInt(idx++, new_order.getId().getO_d_id());
                            }
                            if(new_order.getId().getO_id() == null){
                                throw new NullPointerException("Order id of new-order is null");
                            }
                            else {
                                newOrderStatement.setInt(idx, new_order.getId().getO_id());
                            }
                        }
                        newOrderStatement.addBatch();
                        k++;
                    }
                    if (k != 0 && (k % workConf.getBatchSize()) == 0) {
                        newOrderStatement.executeBatch();
                        newOrderStatement.clearBatch();
                    }
                }
            }
            newOrderStatement.executeBatch();
            newOrderStatement.clearBatch();
        } catch (SQLException se) {
            LOG.error(se.getMessage(), se);
        }
    }

    protected void loadOrderLines(Connection conn, int w_id, int districtsPerWarehouse, int customersPerDistrict) {
        int k = 0;
        try (PreparedStatement orderLineStatement = getInsertStatement(conn, TPCCConstants.TABLENAME_ORDERLINE)) {
            for (int d = 1; d <= districtsPerWarehouse; d++) {
                for (int c = 1; c <= customersPerDistrict; c++) {
                    int count = getRandomCount(w_id, c, d);
                    for (int l = 1; l <= count; l++) {
                        OrderLine order_line = new OrderLine(new Oorder(c,new Customer(c,new District(new Warehouse(w_id),d))),l);
                        order_line.setStock(new Stock(new Warehouse(w_id),new Item(TPCCUtil.randomNumber(1, TPCCConfig.configItemCount, benchmark.rng()))));
                        if(order_line.getId() == null){
                            throw new NullPointerException("Order line id is null");
                        }
                        else {
                            if(order_line.getId().getOorderPK() == null){
                                throw new NullPointerException("Order id associated to the order line is null");
                            }
                            else{
                                if(order_line.getId().getOorderPK().getO_id() == null){
                                    throw new NullPointerException("Order specific id of the order line order is null");
                                }
                                else{
                                    if (order_line.getId().getOorderPK().getO_id() < FIRST_UNPROCESSED_O_ID) {
                                        order_line.setOl_delivery_d(new Timestamp(System.currentTimeMillis()));
                                        order_line.setOl_amount(new BigDecimal(Float.toString(0f)));
                                    } else {
                                        order_line.setOl_delivery_d(null);
                                        // random within [0.01 .. 9,999.99]
                                        order_line.setOl_amount(new BigDecimal(Double.toString(TPCCUtil.randomNumber(1, 999999, benchmark.rng()) / 100.0)));
                                    }
                                }
                            }
                        }
                        order_line.setOl_quantity(5);
                        order_line.setOl_dist_info(TPCCUtil.randomStr(24));

                        int idx = 1;
                        if(order_line.getId() == null){
                            throw new NullPointerException("Order line id is null");
                        }
                        else {
                            if(order_line.getId().getOorderPK() == null){
                                throw new NullPointerException("Order id associated to the order line is null");
                            }
                            else{
                                if(order_line.getId().getOorderPK().getO_w_id() == null){
                                    throw new NullPointerException("Warehouse id of the order line order is null");
                                }
                                else{
                                    orderLineStatement.setInt(idx++, order_line.getId().getOorderPK().getO_w_id());
                                }
                                if(order_line.getId().getOorderPK().getO_d_id() == null){
                                    throw new NullPointerException("District id of the order line order is null");
                                }
                                else{
                                    orderLineStatement.setInt(idx++, order_line.getId().getOorderPK().getO_d_id());
                                }
                                if(order_line.getId().getOorderPK().getO_id() == null){
                                    throw new NullPointerException("Order specific id of the order line order is null");
                                }
                                else{
                                    orderLineStatement.setInt(idx++, order_line.getId().getOorderPK().getO_id());
                                }
                            }
                            if(order_line.getId().getOl_number() == null){
                                throw new NullPointerException("Order number of the order line order is null");
                            }
                            else {
                                orderLineStatement.setInt(idx++, order_line.getId().getOl_number());
                            }
                            if(order_line.getStock() == null){
                                throw new NullPointerException("Stock associated to the order line is null");
                            }
                            else {
                                if(order_line.getStock().getId() == null){
                                    throw new NullPointerException("Stock id of the order line is null");
                                }
                                else {
                                    if(order_line.getStock().getId().getS_i_id() == null){
                                        throw new NullPointerException("Item id of the order line stock is null");
                                    }
                                    else {
                                        orderLineStatement.setLong(idx++, order_line.getStock().getId().getS_i_id());
                                    }
                                }
                            }
                        }
                        if (order_line.getOl_delivery_d() != null) {
                            orderLineStatement.setTimestamp(idx++, order_line.getOl_delivery_d());
                        } else {
                            orderLineStatement.setNull(idx++, 0);
                        }
                        orderLineStatement.setDouble(idx++, order_line.getOl_amount().doubleValue());
                        if(order_line.getStock() ==null){
                            throw new NullPointerException("Stock associated to the order line is null");
                        }
                        else {
                            if(order_line.getStock().getId() ==null){
                                throw new NullPointerException("Stock id of the order line stock is null");
                            }
                            else {
                                if(order_line.getStock().getId().getS_w_id() ==null){
                                    throw new NullPointerException("Warehouse id of the order line stock is null");
                                }
                                else {
                                    orderLineStatement.setLong(idx++, order_line.getStock().getId().getS_w_id());
                                }
                            }
                        }
                        orderLineStatement.setDouble(idx++, order_line.getOl_quantity());
                        orderLineStatement.setString(idx, order_line.getOl_dist_info());
                        orderLineStatement.addBatch();
                        k++;
                        if (k != 0 && (k % workConf.getBatchSize()) == 0) {
                            orderLineStatement.executeBatch();
                            orderLineStatement.clearBatch();
                        }
                    }
                }
            }
            orderLineStatement.executeBatch();
            orderLineStatement.clearBatch();
        } catch (SQLException se) {
            LOG.error(se.getMessage(), se);
        }
    }

}
