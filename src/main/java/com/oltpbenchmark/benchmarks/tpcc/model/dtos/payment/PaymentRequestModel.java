/**
 * BSD 3-Clause License
 * Copyright (c) 2024, Anonymous Peer Review
 */

package com.oltpbenchmark.benchmarks.tpcc.model.dtos.payment;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public class PaymentRequestModel {

    /**
     * The customer's resident "home" warehouse id.
     */
    @NotNull
    @Min(value = 1) //Warehouse identifiers start at 1
    private Integer c_w_id;

    /**
     * The customer's resident "home" district id.
     */
    @NotNull
    @Min(value = 1) //District identifiers start at 1
    @Max(value = 10) //District identifiers end at 10
    private Integer c_d_id;

    /**
     * The payment amount.
     * BigDecimal is mandatory to avoid double and float rounding errors.
     */
    @NotNull
    @DecimalMin(value = "1") // See TPC-C : 2.5.1.3
    @DecimalMax(value = "5000") // See TPC-C : 2.5.1.3
    private BigDecimal h_amount;

    public PaymentRequestModel() {}

    public Integer getC_w_id() {
        return this.c_w_id;
    }

    public void setC_w_id(Integer c_w_id) {
        this.c_w_id = c_w_id;
    }

    public Integer getC_d_id() {
        return this.c_d_id;
    }

    public void setC_d_id(Integer c_d_id) {
        this.c_d_id = c_d_id;
    }

    public BigDecimal getH_amount() {
        return this.h_amount;
    }

    public void setH_amount(BigDecimal h_amount) {
        this.h_amount = h_amount;
    }

    @Override
    public String toString() {
        return "c_w_id=" + this.getC_w_id() +
            ",c_d_id=" + this.getC_d_id() +
            ",h_amount=" + this.getH_amount();
    }
}
