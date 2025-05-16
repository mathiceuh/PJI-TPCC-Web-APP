package com.oltpbenchmark.benchmarks.tpcc.model.dtos.newOrder.response.success;

import com.oltpbenchmark.benchmarks.tpcc.model.dtos.newOrder.NewOrderResponseBuilder;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;
import java.util.stream.Collectors;

public class NewOrderResponseModel {

    /**
     * The id of the warehouse associated to the current "TPC-C terminal"
     * i.e. the terminal where the order was made.
     */
    private Integer w_id;

    /**
     * The id of the district associated to the current "TPC-C terminal"
     * i.e. the terminal where the order was made.
     */
    private Integer d_id;

    /**
     * The customer id.
     */
    private Integer c_id;

    /**
     * The customer's last name.
     */
    private String c_last;

    /**
     * The customer's credit.
     */
    private String c_credit;

    /**
     * The order id.
     */
    private Integer o_id;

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

    public NewOrderResponseModel() {}

    public NewOrderResponseModel(NewOrderResponseBuilder newOrderResponseBuilder) {
        this.setW_id(newOrderResponseBuilder.getBaseResponseModel().getW_id());
        this.setD_id(newOrderResponseBuilder.getBaseResponseModel().getD_id());
        this.setC_id(newOrderResponseBuilder.getBaseResponseModel().getC_id());
        this.setC_last(newOrderResponseBuilder.getBaseResponseModel().getC_last());
        this.setC_credit(newOrderResponseBuilder.getBaseResponseModel().getC_credit());
        this.setO_id(newOrderResponseBuilder.getBaseResponseModel().getO_id());
        this.setC_discount(newOrderResponseBuilder.getAdditionalData().getC_discount());
        this.setW_tax(newOrderResponseBuilder.getAdditionalData().getW_tax());
        this.setD_tax(newOrderResponseBuilder.getAdditionalData().getD_tax());
        this.setO_ol_cnt(newOrderResponseBuilder.getAdditionalData().getO_ol_cnt());
        this.setO_entry_date(newOrderResponseBuilder.getAdditionalData().getO_entry_date());
        this.setTotal_amount(newOrderResponseBuilder.getAdditionalData().getTotal_amount());
        this.setOrder_lines(newOrderResponseBuilder.getAdditionalData().getOrder_lines());
    }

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

    public String getC_last() {
        return this.c_last;
    }

    public void setC_last(String c_last) {
        this.c_last = c_last;
    }

    public String getC_credit() {
        return this.c_credit;
    }

    public void setC_credit(String c_credit) {
        this.c_credit = c_credit;
    }

    public Integer getO_id() {
        return this.o_id;
    }

    public void setO_id(Integer o_id) {
        this.o_id = o_id;
    }

    @Override
    public String toString() {
        // Formatted as key1=value1,key2=value2..
        return "w_id=" + this.getW_id() +
            ",d_id=" + this.getD_id() +
            ",c_id=" + this.getC_id() +
            ",c_last='" + this.getC_last() + "'" +
            ",c_credit='" + this.getC_credit() + "'" +
            ",o_id=" + this.getO_id() +
            ",c_discount=" + this.getC_discount() +
            ",w_tax=" + this.getW_tax() +
            ",d_tax=" + this.getD_tax() +
            ",o_ol_cnt=" + this.getO_ol_cnt() +
            ",o_entry_date='" + this.getO_entry_date() + "'" +
            ",total_amount=" + this.getTotal_amount() +
            ",order_lines=" + this.getOrder_lines().stream().map((ol) -> "("+ ol.toString()+ ")").collect(Collectors.joining(",","[","]"));
    }
}
