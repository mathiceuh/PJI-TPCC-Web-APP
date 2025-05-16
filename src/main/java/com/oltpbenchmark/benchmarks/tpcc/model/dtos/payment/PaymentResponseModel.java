/**
 * BSD 3-Clause License
 * Copyright (c) 2024, Anonymous Peer Review
 */

package com.oltpbenchmark.benchmarks.tpcc.model.dtos.payment;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class PaymentResponseModel {

    /**
     * The id of the warehouse associated to the current "TPC-C terminal"
     * i.e. the terminal where the payment was made.
     */
    private Integer w_id;

    /**
     * The id of the district associated to the current "TPC-C terminal"
     * i.e. the terminal where the payment was made.
     */
    private Integer d_id;

    /**
     * The customer's id.
     */
    private Integer c_id;

    /**
     * The customer's resident "home" warehouse id.
     */
    private Integer c_w_id;

    /**
     * The customer's resident "home" district id.
     */
    private Integer c_d_id;

    /**
     * The payment amount.
     * BigDecimal is mandatory to avoid double and float rounding errors.
     */
    private BigDecimal h_amount;

    /**
     * The payment date.
     */
    private Timestamp h_date;

    /**
     * The first street information of the warehouse associated to the current "TPC-C terminal"
     * i.e. the terminal where the payment was made.
     */
    private String w_street_1;

    /**
     * The second street information of the warehouse associated to the current "TPC-C terminal"
     * i.e. the terminal where the payment was made.
     */
    private String w_street_2;

    /**
     * The city of the warehouse associated to the current "TPC-C terminal"
     * i.e. the terminal where the payment was made.
     */
    private String w_city;

    /**
     * The state of the warehouse associated to the current "TPC-C terminal"
     * i.e. the terminal where the payment was made.
     */
    private String w_state;

    /**
     * The zip of the warehouse associated to the current "TPC-C terminal"
     * i.e. the terminal where the payment was made.
     */
    private String w_zip;

    /**
     * The first street information of the district associated to the current "TPC-C terminal"
     * i.e. the terminal where the payment was made.
     */
    private String d_street_1;

    /**
     * The second street information of the district associated to the current "TPC-C terminal"
     * i.e. the terminal where the payment was made.
     */
    private String d_street_2;

    /**
     * The city of the district associated to the current "TPC-C terminal"
     * i.e. the terminal where the payment was made.
     */
    private String d_city;

    /**
     * The state of the district associated to the current "TPC-C terminal"
     * i.e. the terminal where the payment was made.
     */
    private String d_state;

    /**
     * The zip of the district associated to the current "TPC-C terminal"
     * i.e. the terminal where the payment was made.
     */
    private String d_zip;

    /**
     * The customer's first name.
     */
    private String c_first;

    /**
     * The customer's middle name.
     */
    private String c_middle;

    /**
     * The customer's last name.
     */
    private String c_last;

    /**
     * The first street information of the customer.
     */
    private String c_street_1;

    /**
     * The second street information of the customer.
     */
    private String c_street_2;

    /**
     * The customer's city.
     */
    private String c_city;

    /**
     * The customer's state.
     */
    private String c_state;

    /**
     * The customer's zip.
     */
    private String c_zip;

    /**
     * The customer's phone.
     */
    private String c_phone;

    /**
     * The date on which the customer was registered in the system.
     */
    private Timestamp c_since;

    /**
     * The customer's credit.
     */
    private String c_credit;

    /**
     * The customer's credit limit.
     * BigDecimal is mandatory to avoid double and float rounding errors.
     */
    private BigDecimal c_credit_lim;

    /**
     * The customer's discount.
     */
    private Float c_discount;

    /**
     * The customer's balance.
     * BigDecimal is mandatory to avoid double and float rounding errors.
     */
    private BigDecimal c_balance;

    /**
     * Miscellaneous customer information.
     */
    private String c_data;

    public PaymentResponseModel(){}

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

    public Timestamp getH_date() {
        return this.h_date;
    }

    public void setH_date(Timestamp h_date) {
        this.h_date = h_date;
    }

    public String getW_street_1() {
        return this.w_street_1;
    }

    public void setW_street_1(String w_street_1) {
        this.w_street_1 = w_street_1;
    }

    public String getW_street_2() {
        return this.w_street_2;
    }

    public void setW_street_2(String w_street_2) {
        this.w_street_2 = w_street_2;
    }

    public String getW_city() {
        return this.w_city;
    }

    public void setW_city(String w_city) {
        this.w_city = w_city;
    }

    public String getW_state() {
        return this.w_state;
    }

    public void setW_state(String w_state) {
        this.w_state = w_state;
    }

    public String getW_zip() {
        return this.w_zip;
    }

    public void setW_zip(String w_zip) {
        this.w_zip = w_zip;
    }

    public String getD_street_1() {
        return this.d_street_1;
    }

    public void setD_street_1(String d_street_1) {
        this.d_street_1 = d_street_1;
    }

    public String getD_street_2() {
        return this.d_street_2;
    }

    public void setD_street_2(String d_street_2) {
        this.d_street_2 = d_street_2;
    }

    public String getD_city() {
        return this.d_city;
    }

    public void setD_city(String d_city) {
        this.d_city = d_city;
    }

    public String getD_state() {
        return this.d_state;
    }

    public void setD_state(String d_state) {
        this.d_state = d_state;
    }

    public String getD_zip() {
        return this.d_zip;
    }

    public void setD_zip(String d_zip) {
        this.d_zip = d_zip;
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

    public String getC_street_1() {
        return this.c_street_1;
    }

    public void setC_street_1(String c_street_1) {
        this.c_street_1 = c_street_1;
    }

    public String getC_street_2() {
        return this.c_street_2;
    }

    public void setC_street_2(String c_street_2) {
        this.c_street_2 = c_street_2;
    }

    public String getC_city() {
        return this.c_city;
    }

    public void setC_city(String c_city) {
        this.c_city = c_city;
    }

    public String getC_state() {
        return this.c_state;
    }

    public void setC_state(String c_state) {
        this.c_state = c_state;
    }

    public String getC_zip() {
        return this.c_zip;
    }

    public void setC_zip(String c_zip) {
        this.c_zip = c_zip;
    }

    public String getC_phone() {
        return this.c_phone;
    }

    public void setC_phone(String c_phone) {
        this.c_phone = c_phone;
    }

    public Timestamp getC_since() {
        return this.c_since;
    }

    public void setC_since(Timestamp c_since) {
        this.c_since = c_since;
    }

    public String getC_credit() {
        return this.c_credit;
    }

    public void setC_credit(String c_credit) {
        this.c_credit = c_credit;
    }

    public BigDecimal getC_credit_lim() {
        return this.c_credit_lim;
    }

    public void setC_credit_lim(BigDecimal c_credit_lim) {
        this.c_credit_lim = c_credit_lim;
    }

    public Float getC_discount() {
        return this.c_discount;
    }

    public void setC_discount(Float c_discount) {
        this.c_discount = c_discount;
    }

    public BigDecimal getC_balance() {
        return this.c_balance;
    }

    public void setC_balance(BigDecimal c_balance) {
        this.c_balance = c_balance;
    }

    public String getC_data() {
        return this.c_data;
    }

    public void setC_data(String c_data) {
        this.c_data = c_data;
    }

    @Override
    public String toString() {
        // Formatted as key1=value1,key2=value2..
        return "w_id=" + this.getW_id() +
            ",d_id=" + this.getD_id() +
            ",c_id=" + this.getC_id() +
            ",c_w_id=" + this.getC_w_id() +
            ",c_d_id=" + this.getC_d_id() +
            ",h_amount=" + this.getH_amount() +
            ",h_date='" + this.getH_date() + "'" +
            ",w_street_1='" + this.getW_street_1() + "'" +
            ",w_street_2='" + this.getW_street_2() + "'" +
            ",w_city='" + this.getW_city() + "'" +
            ",w_state='" + this.getW_state() + "'" +
            ",w_zip='" + this.getW_zip() + "'" +
            ",d_street_1='" + this.getD_street_1() + "'" +
            ",d_street_2='" + this.getD_street_2() + "'" +
            ",d_city='" + this.getD_city() + "'" +
            ",d_state='" + this.getD_state() + "'" +
            ",d_zip='" + this.getD_zip() + "'" +
            ",c_first='" + this.getC_first() + "'" +
            ",c_middle='" + this.getC_middle() + "'" +
            ",c_last='" + this.getC_last() + "'" +
            ",c_street_1='" + this.getC_street_1() + "'" +
            ",c_street_2='" + this.getC_street_2() + "'" +
            ",c_city='" + this.getC_city() + "'" +
            ",c_state='" + this.getC_state() + "'" +
            ",c_zip='" + this.getC_zip() + "'" +
            ",c_phone='" + this.getC_phone() + "'" +
            ",c_since='" + this.getC_since() + "'" +
            ",c_credit='" + this.getC_credit() + "'" +
            ",c_credit_lim=" + this.getC_credit_lim() +
            ",c_discount=" + this.getC_discount() +
            ",c_balance=" + this.getC_balance() +
            ",c_data='" + this.getC_data() + "'";
    }
}
