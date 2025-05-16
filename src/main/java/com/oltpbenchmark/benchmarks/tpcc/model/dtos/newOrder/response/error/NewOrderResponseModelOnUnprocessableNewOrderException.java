package com.oltpbenchmark.benchmarks.tpcc.model.dtos.newOrder.response.error;

import com.oltpbenchmark.benchmarks.tpcc.model.dtos.newOrder.NewOrderResponseBuilder;

public class NewOrderResponseModelOnUnprocessableNewOrderException {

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
     * The exception message.
     */
    private String message;

    public NewOrderResponseModelOnUnprocessableNewOrderException() {}

    public NewOrderResponseModelOnUnprocessableNewOrderException(NewOrderResponseBuilder newOrderResponseBuilder) {
        this.setW_id(newOrderResponseBuilder.getBaseResponseModel().getW_id());
        this.setD_id(newOrderResponseBuilder.getBaseResponseModel().getD_id());
        this.setC_id(newOrderResponseBuilder.getBaseResponseModel().getC_id());
        this.setC_last(newOrderResponseBuilder.getBaseResponseModel().getC_last());
        this.setC_credit(newOrderResponseBuilder.getBaseResponseModel().getC_credit());
        this.setO_id(newOrderResponseBuilder.getBaseResponseModel().getO_id());
        this.setMessage(newOrderResponseBuilder.getMessage());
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
            ",d_id=" + this.getD_id() +
            ",c_id=" + this.getC_id() +
            ",c_last='" + this.getC_last() + "'" +
            ",c_credit='" + this.getC_credit() + "'" +
            ",o_id=" + this.getO_id() +
            ",message='" + this.getMessage() + "'";
    }
}
