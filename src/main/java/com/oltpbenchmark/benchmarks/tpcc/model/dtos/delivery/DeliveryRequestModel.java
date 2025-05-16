/**
 * BSD 3-Clause License
 * Copyright (c) 2024, Anonymous Peer Review
 */

package com.oltpbenchmark.benchmarks.tpcc.model.dtos.delivery;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class DeliveryRequestModel {

    /**
     * The id of the warehouse associated to the current "TPC-C terminal"
     * i.e. the terminal where the delivery was made.
     */
    @NotNull
    @Min(value = 1) //Warehouse identifiers start at 1
    private Integer w_id;

    /**
     * The delivery carrier id.
     */
    @NotNull
    @Min(value = 1)
    @Max(value = 10)
    private Integer o_carrier_id; // See TPC-C 2.7.1.2

    /**
     * The upper (highest) id of the districts associated to the current "TPC-C terminal"
     * i.e. the terminal where the delivery was made.
     */
    @NotNull
    @Min(value = 1) //District identifiers start at 1
    @Max(value = 10) //District identifiers end at 10
    private Integer district_upper_id;

    public DeliveryRequestModel() {}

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

    public Integer getDistrict_upper_id() {
        return this.district_upper_id;
    }

    public void setDistrict_upper_id(Integer district_upper_id) {
        this.district_upper_id = district_upper_id;
    }

    @Override
    public String toString() {
        return "w_id=" + this.getW_id() +
            ",o_carrier_id=" + this.getO_carrier_id() +
            ",district_upper_id=" + this.getDistrict_upper_id();
    }
}
