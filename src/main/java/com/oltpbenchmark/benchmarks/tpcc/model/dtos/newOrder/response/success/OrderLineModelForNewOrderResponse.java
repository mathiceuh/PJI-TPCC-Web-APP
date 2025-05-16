package com.oltpbenchmark.benchmarks.tpcc.model.dtos.newOrder.response.success;

import java.math.BigDecimal;

public class OrderLineModelForNewOrderResponse {

    /**
     * The id of the warehouse that supply the item.
     */
    private Integer ol_supply_w_id;

    /**
     * The item id.
     */
    private Integer ol_i_id;

    /**
     * The item name.
     */
    private String i_name;

    /**
     * The item quantity.
     */
    private Integer ol_quantity;

    /**
     * The remaining stock quantity for the order line item.
     */
    private Integer s_quantity;

    /**
     * The item brand.
     */
    private String brand_generic;

    /**
     * The item price.
     * BigDecimal is mandatory to avoid double and float rounding errors.
     */
    private BigDecimal i_price;

    /**
     * The order line amount.
     * BigDecimal is mandatory to avoid double and float rounding errors.
     */
    private BigDecimal ol_amount;

    public OrderLineModelForNewOrderResponse() {}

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

    public String getI_name() {
        return this.i_name;
    }

    public void setI_name(String i_name) {
        this.i_name = i_name;
    }

    public Integer getOl_quantity() {
        return this.ol_quantity;
    }

    public void setOl_quantity(Integer ol_quantity) {
        this.ol_quantity = ol_quantity;
    }

    public Integer getS_quantity() {
        return this.s_quantity;
    }

    public void setS_quantity(Integer s_quantity) {
        this.s_quantity = s_quantity;
    }

    public String getBrand_generic() {
        return this.brand_generic;
    }

    public void setBrand_generic(String brand_generic) {
        this.brand_generic = brand_generic;
    }

    public BigDecimal getI_price() {
        return this.i_price;
    }

    public void setI_price(BigDecimal i_price) {
        this.i_price = i_price;
    }

    public BigDecimal getOl_amount() {
        return this.ol_amount;
    }

    public void setOl_amount(BigDecimal ol_amount) {
        this.ol_amount = ol_amount;
    }

    @Override
    public String toString() {
        return "ol_supply_w_id=" + this.getOl_supply_w_id() +
            ",ol_i_id=" + this.getOl_i_id() +
            ",i_name='" + this.getI_name() + "'" +
            ",ol_quantity=" + this.getOl_quantity() +
            ",s_quantity=" + this.getS_quantity() +
            ",brand_generic='" + this.getBrand_generic() + "'" +
            ",i_price=" + this.getI_price() +
            ",ol_amount=" + this.getOl_amount();
    }
}