/*
 * Copyright 2020 by OLTPBenchmark Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */
// Modified and licensed under BSD 3-Clause License
// Copyright (c) 2024, Anonymous Peer Review All rights reserved.

package com.oltpbenchmark.benchmarks.tpcc.model.entities;

import com.oltpbenchmark.benchmarks.tpcc.model.entities.primarykeys.OrderLinePK;
import jakarta.annotation.Nullable;
import jakarta.persistence.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.Objects;

@Entity
@Table(name = "order_line")
@NamedQueries({
    @NamedQuery(
        name = "OrderLine.stocklevel.getStockCountJPQL",
        query = "SELECT COUNT(DISTINCT ol.stock.id.s_i_id) FROM OrderLine ol WHERE ol.id.oorderPK.o_w_id = :orderLineWarehouseId AND ol.id.oorderPK.o_d_id = :orderLineDistrictId AND ol.id.oorderPK.o_id < :orderLineOorderIdTop AND ol.id.oorderPK.o_id >= :orderLineOorderIdBottom AND ol.stock.s_quantity < :threshold"
    ),
    @NamedQuery(
        name = "OrderLine.delivery.getOrderLineTotalJPQL",
        query = "SELECT SUM(ol.ol_amount) FROM OrderLine ol WHERE ol.id.oorderPK.o_id = :orderLineOorderId AND ol.id.oorderPK.o_d_id = :orderLineDistrictId AND ol.id.oorderPK.o_w_id = :orderLineWarehouseId"
    )
})
public class OrderLine extends AbstractEntityWithForeignKeyRelationship<OrderLinePK> implements Serializable {

    //#########################
    // The entity identifier
    //#########################

    @AttributeOverride(name="ol_number", column=@Column(name = "ol_number"))
    @EmbeddedId
    private OrderLinePK id;

    @MapsId("oorderPK")
    @JoinColumns({
        @JoinColumn(name="ol_w_id", referencedColumnName="o_w_id") ,// Column name : ol_w_id
        @JoinColumn(name="ol_d_id", referencedColumnName="o_d_id"), // Column name : ol_d_id
        @JoinColumn(name="ol_o_id", referencedColumnName="o_id") // Column name : ol_o_id
    })
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Oorder oorder; // FOREIGN KEY FROM oorder used to make the composite PRIMARY KEY

    //###############
    // COLUMNS
    //###############

    @JoinColumns({
        @JoinColumn(name="ol_supply_w_id", referencedColumnName="s_w_id"), // Column name : ol_supply_w_id
        @JoinColumn(name="ol_i_id", referencedColumnName="s_i_id"), // Column name : ol_i_id
    })
    @ManyToOne(fetch = FetchType.LAZY)
    private Stock stock; // FOREIGN KEY FROM stock

    @Column(name = "ol_quantity")
    private Integer ol_quantity;

    @Column(name = "ol_delivery_d")
    private Timestamp ol_delivery_d;

    @Column(name = "ol_amount")
    private BigDecimal ol_amount;

    @Column(name = "ol_dist_info")
    private String ol_dist_info;

    public OrderLine (){
        this.id = new OrderLinePK();
    }

    public OrderLine(Oorder oorder, Integer ol_number){
        this();
        this.setOl_number(ol_number);
        this.setOorder(oorder);
    }

    @Override
    public OrderLinePK getId() {
        return this.id;
    }

    @Override
    public void setId(OrderLinePK id) {
        this.id = id;
    }

    /**
     * As the primary key can be modified directly via the instance returned by OrderLine#getId(),
     * this method checks that the values of the foreign key referenced in the primary key
     * match the values of the related fields in the relationship referenced in the primary key.
     * In particular, to guarantee consistency, this check must be triggered before the object is persisted in the database.
     * Note: For updates, no verification is required,
     * as the persistence provider must ensure that the primary key of a managed entity is not modified.
     * @throws IllegalStateException If the values do not match.
     */
    @Override
    protected void onPersistCheckIdFieldsValuesMatchForeignKeyFieldsValues() throws IllegalStateException {
        if(this.getOorder() != null && this.getOorder().getId() != null && this.getId() != null && this.getId().getOorderPK() != null){
            if(!this.getOorder().getId().equals(this.getId().getOorderPK())){
                throw new IllegalStateException("Composite primary key values and foreign key values must be equals");
            }
        }
    }

    @Nullable
    public Integer getOl_number() {
        if(this.getId() != null)
            return this.getId().getOl_number();
        else
            return null;
    }

    /**
     * Sets the order line specific number.
     * @param ol_number The order line specific number.
     * @throws IllegalStateException If OrderLine#getId() is {@literal null}.
     */
    public void setOl_number(Integer ol_number) throws IllegalStateException {
        if(this.getId() != null)
            this.getId().setOl_number(ol_number);
        else
            throw new IllegalStateException("Primary key is null");
    }

    @Nullable
    public Oorder getOorder() {
        return this.oorder;
    }

    /**
     * Sets the associated Oorder.
     * @param oorder The associated Oorder.
     * @throws IllegalStateException If OrderLine#getId() is {@literal null}.
     */
    public void setOorder(Oorder oorder) throws IllegalStateException {
        if(this.getId() != null){
            this.oorder = oorder;
            if(this.oorder != null){
                this.getId().setOorderPK(this.oorder.getId() != null ? this.oorder.getId().getDeepCopy() : null);
            }
        }
        else {
            throw new IllegalStateException("Primary key is null");
        }
    }

    @Nullable
    public Stock getStock() {
        return this.stock;
    }

    public void setStock(Stock stock) {
        this.stock = stock;
    }

    public Integer getOl_quantity() {
        return this.ol_quantity;
    }

    public void setOl_quantity(Integer ol_quantity) {
        this.ol_quantity = ol_quantity;
    }

    public Timestamp getOl_delivery_d() {
        return this.ol_delivery_d;
    }

    public void setOl_delivery_d(Timestamp ol_delivery_d) {
        this.ol_delivery_d = ol_delivery_d;
    }

    public BigDecimal getOl_amount() {
        return this.ol_amount;
    }

    public void setOl_amount(BigDecimal ol_amount) {
        this.ol_amount = ol_amount;
    }

    public String getOl_dist_info() {
        return this.ol_dist_info;
    }

    public void setOl_dist_info(String ol_dist_info) {
        this.ol_dist_info = ol_dist_info;
    }

    @Override
    public String toString() {
        // If this method is called on a lazily fetched object, a query is performed.
        StringBuilder sb = new StringBuilder("\n***************** OrderLine ********************");

        if(this.getId() != null){
            sb.append("\n*      ol_number = ").append(this.getId().getOl_number());
            if(this.getId().getOorderPK() != null){
                sb.append("\n*        ol_w_id = ").append(this.getId().getOorderPK().getO_w_id())
                    .append("\n*        ol_d_id = ").append(this.getId().getOorderPK().getO_d_id())
                    .append("\n*        ol_o_id = ").append(this.getId().getOorderPK().getO_id());
            }
            else {
                sb.append("\n*        ol_w_id = null")
                    .append("\n*        ol_d_id = null")
                    .append("\n*        ol_o_id = null");
            }
        }
        else {
            sb.append("\n*      ol_number = null")
                .append("\n*        ol_w_id = null")
                .append("\n*        ol_d_id = null")
                .append("\n*        ol_o_id = null");
        }

        if(this.getStock() != null && this.getStock().getId() != null){
            sb.append("\n*        ol_i_id = ").append(this.getStock().getId().getS_i_id())
                .append("\n* ol_supply_w_id = ").append(this.getStock().getId().getS_w_id());
        }
        else {
            sb.append("\n*        ol_i_id = null")
                .append("\n* ol_supply_w_id = null");
        }
        sb.append("\n*  ol_delivery_d = ").append(this.getOl_delivery_d())
            .append("\n*      ol_amount = ").append(this.getOl_amount())
            .append("\n*    ol_quantity = ").append(this.getOl_quantity())
            .append("\n*   ol_dist_info = ").append(this.getOl_dist_info())
            .append("\n**********************************************");
        return sb.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof OrderLine))
            return false;
        OrderLine other = (OrderLine) o;
        // Given how the domain is implemented (Identifier not autogenerated), comparing identifiers is not a problem.
        // In addition, in case of lazy loading, comparing other fields will lead to proxy initialization.
        return this.getId() != null // This entity must not be in a transient state
            && other.getId() != null // If the other is a JPA entity, it must not be in a transient state.
            && Objects.equals(this.getId(), other.getId());
    }

    @Override
    public int hashCode() {
        // In case of lazy loading, the JPA provider might use a proxy class,
        // so it's preferable not to use “getClass().hashCode()”.
        return "OrderLine".hashCode();
    }
}
