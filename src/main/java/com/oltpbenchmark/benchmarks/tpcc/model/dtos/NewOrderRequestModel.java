/**
 * BSD 3-Clause License
 * Copyright (c) 2024, Anonymous Peer Review
 */

package com.oltpbenchmark.benchmarks.tpcc.model.dtos;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public class NewOrderRequestModel {

    /**
     * The customer id.
     */
    @NotNull
    @Min(value = 0)
    private Integer c_id;

    /**
     * The order-lines to proceed.
     */
    @Valid
    @NotNull
    @Size(min = 5, max = 15) // See TPC-C: O_OL_CNT
    private List<OrderLineModel> order_lines;

    public static class OrderLineModel {

        /**
         * The item id.
         */
        @NotNull
        private Integer ol_i_id;

        /**
         * The id of the warehouse that supply the item.
         */
        @NotNull
        @Min(value = 1) //Warehouse identifiers start at 1
        private Integer ol_supply_w_id;

        /**
         * The item quantity.
         */
        @NotNull
        @Min(value = 1) // See TPC-C: OL_QUANTITY
        @Max(value = 10) // See TPC-C: OL_QUANTITY
        private Integer ol_quantity;

        public OrderLineModel(){}

        public Integer getOl_i_id() {
            return this.ol_i_id;
        }

        public void setOl_i_id(Integer ol_i_id) {
            this.ol_i_id = ol_i_id;
        }

        public Integer getOl_supply_w_id() {
            return this.ol_supply_w_id;
        }

        public void setOl_supply_w_id(Integer ol_supply_w_id) {
            this.ol_supply_w_id = ol_supply_w_id;
        }

        public Integer getOl_quantity() {
            return this.ol_quantity;
        }

        public void setOl_quantity(Integer ol_quantity) {
            this.ol_quantity = ol_quantity;
        }
    }

    public NewOrderRequestModel() {}

    public Integer getC_id() {
        return this.c_id;
    }

    public void setC_id(Integer c_id) {
        this.c_id = c_id;
    }

    public List<OrderLineModel> getOrder_lines() {
        return this.order_lines;
    }

    public void setOrder_lines(List<OrderLineModel> order_lines) {
        this.order_lines = order_lines;
    }
}
