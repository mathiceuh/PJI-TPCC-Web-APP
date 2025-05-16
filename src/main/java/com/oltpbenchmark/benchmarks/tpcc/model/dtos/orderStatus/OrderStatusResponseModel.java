/**
 * BSD 3-Clause License
 * Copyright (c) 2024, Anonymous Peer Review
 */

package com.oltpbenchmark.benchmarks.tpcc.model.dtos.orderStatus;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;
import java.util.stream.Collectors;

public class OrderStatusResponseModel {

    /**
     * The id of the warehouse associated to the current "TPC-C terminal"
     * i.e. the terminal where the order status was checked.
     */
    private Integer w_id;

    /**
     * The id of the district associated to the current "TPC-C terminal"
     * i.e. the terminal where the order status was checked.
     */
    private Integer d_id;

    /**
     * The customer id.
     */
    private Integer c_id;

    /**
     * The customer first name.
     */
    private String c_first;

    /**
     * The customer middle name.
     */
    private String c_middle;

    /**
     * The customer last name.
     */
    private String c_last;

    /**
     * The customer balance.
     * BigDecimal is mandatory to avoid double and float rounding errors.
     */
    private BigDecimal c_balance;

    /**
     * The order id.
     */
    private Integer o_id;

    /**
     * The date on which the order was created.
     */
    private Timestamp o_entry_d;

    /**
     * The carrier id which delivered the order.
     */
    private Integer o_carrier_id;

    /**
     * The order-lines processed.
     */
    private List<OrderLineResponseModel> order_lines;

    public static class OrderLineResponseModel {

        /**
         * The id of the warehouse that supply the item.
         */
        private Integer ol_supply_w_id;

        /**
         * The item id.
         */
        private Integer ol_i_id;

        /**
         * The item quantity.
         */
        private Integer ol_quantity;

        /**
         * The order line amount.
         * BigDecimal is mandatory to avoid double and float rounding errors.
         */
        private BigDecimal ol_amount;

        /**
         * The date on which the order was delivered.
         */
        private Timestamp ol_delivery_d;

        public OrderLineResponseModel(){}

        public Integer getOl_supply_w_id() {
            return this.ol_supply_w_id;
        }

        public void setOl_supply_w_id(Integer ol_supply_w_id) {
            this.ol_supply_w_id = ol_supply_w_id;
        }

        public Integer getOl_i_id() {
            return this.ol_i_id;
        }

        public void setOl_i_id(Integer ol_i_id) {
            this.ol_i_id = ol_i_id;
        }

        public Integer getOl_quantity() {
            return this.ol_quantity;
        }

        public void setOl_quantity(Integer ol_quantity) {
            this.ol_quantity = ol_quantity;
        }

        public BigDecimal getOl_amount() {
            return this.ol_amount;
        }

        public void setOl_amount(BigDecimal ol_amount) {
            this.ol_amount = ol_amount;
        }

        public Timestamp getOl_delivery_d() {
            return this.ol_delivery_d;
        }

        public void setOl_delivery_d(Timestamp ol_delivery_d) {
            this.ol_delivery_d = ol_delivery_d;
        }

        @Override
        public String toString() {
            // Formatted as key1=value1,key2=value2..
            return "ol_supply_w_id=" + this.getOl_supply_w_id() +
                ",ol_i_id=" + this.getOl_i_id() +
                ",ol_quantity=" + this.getOl_quantity() +
                ",ol_amount=" + this.getOl_amount() +
                ",ol_delivery_d='" + this.getOl_delivery_d() + "'";
        }
    }

    public OrderStatusResponseModel(){}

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

    public Integer getC_id() {
         return this.c_id;
    }

    public void setC_id(Integer c_id) {
        this.c_id = c_id;
    }

    public String getC_first() {
         return this.c_first;
    }

    public void setC_first(String c_first) {
        this.c_first = c_first;
    }

    public String getC_middle() {
         return this.c_middle;
    }

    public void setC_middle(String c_middle) {
        this.c_middle = c_middle;
    }

    public String getC_last() {
         return this.c_last;
    }

    public void setC_last(String c_last) {
        this.c_last = c_last;
    }

    public BigDecimal getC_balance() {
         return this.c_balance;
    }

    public void setC_balance(BigDecimal c_balance) {
        this.c_balance = c_balance;
    }

    public Integer getO_id() {
         return this.o_id;
    }

    public void setO_id(Integer o_id) {
        this.o_id = o_id;
    }

    public Timestamp getO_entry_d() {
         return this.o_entry_d;
    }

    public void setO_entry_d(Timestamp o_entry_d) {
        this.o_entry_d = o_entry_d;
    }

    public Integer getO_carrier_id() {
         return this.o_carrier_id;
    }

    public void setO_carrier_id(Integer o_carrier_id) {
        this.o_carrier_id = o_carrier_id;
    }

    public List<OrderLineResponseModel> getOrder_lines() {
         return this.order_lines;
    }

    public void setOrder_lines(List<OrderLineResponseModel> order_lines) {
        this.order_lines = order_lines;
    }

    @Override
    public String toString() {
        // Formatted as key1=value1,key2=value2..
        return "w_id=" + this.getW_id() +
                ",d_id=" + this.getD_id() +
                ",c_id=" + this.getC_id() +
                ",c_first='" + this.getC_first() + "'" +
                ",c_middle='" + this.getC_middle() + "'" +
                ",c_last='" + this.getC_last() + "'" +
                ",c_balance=" + this.getC_balance() +
                ",o_id=" + this.getO_id() +
                ",o_entry_d='" + this.getO_entry_d() + "'" +
                ",o_carrier_id=" + this.getO_carrier_id() +
                ",order_lines=" + this.getOrder_lines().stream().map((ol) -> "("+ ol.toString()+ ")").collect(Collectors.joining(",","[","]"));
    }
}
