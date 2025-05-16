package com.oltpbenchmark.benchmarks.tpcc.model.dtos.newOrder.response.success;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;
import java.util.stream.Collectors;

public class AdditionalDataForNewOrderResponse {

    /**
     * The customer's discount.
     */
    private Float c_discount;

    /**
     * The tax of the warehouse associated to the current "TPC-C terminal"
     * i.e. the terminal where the order was made.
     */
    private Double w_tax;

    /**
     * The tax of the district associated to the current "TPC-C terminal"
     * i.e. the terminal where the order was made.
     */
    private Float d_tax;

    /**
     * The number of order-lines in the proceeded order.
     */
    private Integer o_ol_cnt;

    /**
     * The date on which the order was processed.
     */
    private Timestamp o_entry_date;

    /**
     * The order's total amount.
     * BigDecimal is mandatory to avoid double and float rounding errors.
     */
    private BigDecimal total_amount;

    /**
     * The order-lines processed.
     */
    private List<OrderLineModelForNewOrderResponse> order_lines;

    public AdditionalDataForNewOrderResponse() {}

    public Float getC_discount() {
        return this.c_discount;
    }

    public void setC_discount(Float c_discount) {
        this.c_discount = c_discount;
    }

    public Double getW_tax() {
        return this.w_tax;
    }

    public void setW_tax(Double w_tax) {
        this.w_tax = w_tax;
    }

    public Float getD_tax() {
        return this.d_tax;
    }

    public void setD_tax(Float d_tax) {
        this.d_tax = d_tax;
    }

    public Integer getO_ol_cnt() {
        return this.o_ol_cnt;
    }

    public void setO_ol_cnt(Integer o_ol_cnt) {
        this.o_ol_cnt = o_ol_cnt;
    }

    public Timestamp getO_entry_date() {
        return this.o_entry_date;
    }

    public void setO_entry_date(Timestamp o_entry_date) {
        this.o_entry_date = o_entry_date;
    }

    public BigDecimal getTotal_amount() {
        return this.total_amount;
    }

    public void setTotal_amount(BigDecimal total_amount) {
        this.total_amount = total_amount;
    }

    public List<OrderLineModelForNewOrderResponse> getOrder_lines() {
        return this.order_lines;
    }

    public void setOrder_lines(List<OrderLineModelForNewOrderResponse> order_lines) {
        this.order_lines = order_lines;
    }

    @Override
    public String toString() {
        // Formatted as key1=value1,key2=value2..
        return "c_discount=" + this.getC_discount() +
            ",w_tax=" + this.getW_tax() +
            ",d_tax=" + this.getD_tax() +
            ",o_ol_cnt=" + this.getO_ol_cnt() +
            ",o_entry_date='" + this.getO_entry_date() + "'" +
            ",total_amount=" + this.getTotal_amount() +
            ",order_lines=" + this.getOrder_lines().stream().map((ol) -> "("+ ol.toString()+ ")").collect(Collectors.joining(",","[","]"));
    }
}