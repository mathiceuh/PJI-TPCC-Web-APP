/**
 * BSD 3-Clause License
 * Copyright (c) 2024, Anonymous Peer Review
 */

package com.oltpbenchmark.benchmarks.tpcc.model.dtos.delivery;

public class DeliveryResponseModel {

    /**
     * The id of the warehouse associated to the current "TPC-C terminal"
     * i.e. the terminal where the delivery was made.
     */
    private Integer w_id;

    /**
     * The delivery carrier id.
     */
    private Integer o_carrier_id;

    /**
     * The delivery message.
     */
    private String message;

    public DeliveryResponseModel(){}

    public Integer getW_id() {
        return this.w_id;
    }

    public void setW_id(Integer w_id) {
        this.w_id = w_id;
    }

    public Integer getO_carrier_id() {
        return this.o_carrier_id;
    }

    public void setO_carrier_id(Integer o_carrier_id) {
        this.o_carrier_id = o_carrier_id;
    }

    public String getMessage() {
        return this.message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    @Override
    public String toString() {
        // Formatted as key1=value1,key2=value2..
        return "w_id=" + this.getW_id() +
            ",o_carrier_id=" + this.getO_carrier_id() +
            ",message='" + this.getMessage() + '\'';
    }
}
