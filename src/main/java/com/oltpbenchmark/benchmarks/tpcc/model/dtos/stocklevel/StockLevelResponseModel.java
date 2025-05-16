/**
 * BSD 3-Clause License
 * Copyright (c) 2024, Anonymous Peer Review
 */

package com.oltpbenchmark.benchmarks.tpcc.model.dtos.stocklevel;

public class StockLevelResponseModel {

    /**
     * The id of the warehouse associated to the current "TPC-C terminal"
     * i.e. the terminal where the stock level is checked.
     */
    private Integer w_id;

    /**
     * The id of the district associated to the current "TPC-C terminal"
     * i.e. the terminal where the stock level is checked.
     */
    private Integer d_id;

    /**
     * The threshold of minimum quantity in stock.
     */
    private Integer threshold;

    /**
     * The number of items having a stock lower than the threshold.
     */
    private Long low_stock;

    public StockLevelResponseModel(){}

    public Integer getW_id() {
        return this.w_id;
    }

    public void setW_id(Integer w_id) {
        this.w_id = w_id;
    }

    public Integer getD_id() {
        return this.d_id;
    }

    public void setD_id(Integer d_id) {
        this.d_id = d_id;
    }

    public Integer getThreshold() {
        return this.threshold;
    }

    public void setThreshold(Integer threshold) {
        this.threshold = threshold;
    }

    public Long getLow_stock() {
        return this.low_stock;
    }

    public void setLow_stock(Long low_stock) {
        this.low_stock = low_stock;
    }

    @Override
    public String toString() {
        // Formatted as key1=value1,key2=value2..
        return "w_id=" + this.getW_id() +
            ",d_id=" + this.getD_id() +
            ",threshold=" + this.getThreshold() +
            ",low_stock=" + this.getLow_stock();
    }
}
