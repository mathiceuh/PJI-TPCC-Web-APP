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

import com.oltpbenchmark.benchmarks.tpcc.model.entities.primarykeys.StockPK;
import jakarta.annotation.Nullable;
import jakarta.persistence.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "stock")
public class Stock extends AbstractEntityWithForeignKeyRelationship<StockPK> implements Serializable {

    //#########################
    // The entity identifier
    //#########################

    @EmbeddedId
    private StockPK id;

    @JoinColumn(name="s_i_id", referencedColumnName="i_id",insertable = false, updatable = false)// Column name : s_i_id
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Item item; // FOREIGN KEY FROM item used to make the composite PRIMARY KEY

    @JoinColumn(name="s_w_id", referencedColumnName="w_id",insertable = false, updatable = false)// Column name : s_w_id
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Warehouse warehouse; // FOREIGN KEY FROM warehouse used to make the composite PRIMARY KEY

    //##################################################
    // Bi-directional relationships
    //##################################################

    @OneToMany(
        mappedBy = "stock",
        cascade = CascadeType.REMOVE,
        orphanRemoval = true,
        fetch = FetchType.LAZY
    )
    private List<OrderLine> orderLines;

    //###############
    // COLUMNS
    //###############

    @Column(name = "s_order_cnt")
    private Integer s_order_cnt;

    @Column(name = "s_remote_cnt")
    private Integer s_remote_cnt;

    @Column(name = "s_quantity")
    private Integer s_quantity;

    @Column(name = "s_ytd")
    private BigDecimal s_ytd;

    @Column(name = "s_data")
    private String s_data;

    @Column(name = "s_dist_01")
    private String s_dist_01;

    @Column(name = "s_dist_02")
    private String s_dist_02;

    @Column(name = "s_dist_03")
    private String s_dist_03;

    @Column(name = "s_dist_04")
    private String s_dist_04;

    @Column(name = "s_dist_05")
    private String s_dist_05;

    @Column(name = "s_dist_06")
    private String s_dist_06;

    @Column(name = "s_dist_07")
    private String s_dist_07;

    @Column(name = "s_dist_08")
    private String s_dist_08;

    @Column(name = "s_dist_09")
    private String s_dist_09;

    @Column(name = "s_dist_10")
    private String s_dist_10;

    public Stock (){
        this.id = new StockPK();
    }

    public Stock(Warehouse warehouse, Item item){
        this();
        this.setWarehouse(warehouse);
        this.setItem(item);
    }

    @Override
    public StockPK getId() {
        return this.id;
    }

    @Override
    public void setId(StockPK id) {
        this.id = id;
    }

    /**
     * As the primary key can be modified directly via the instance returned by Stock#getId(),
     * this method checks that the values of the foreign key referenced in the primary key
     * match the values of the related fields in the relationship referenced in the primary key.
     * In particular, to guarantee consistency, this check must be triggered before the object is persisted in the database.
     * Note: For updates, no verification is required,
     * as the persistence provider must ensure that the primary key of a managed entity is not modified.
     * @throws IllegalStateException If the values do not match.
     */
    @Override
    protected void onPersistCheckIdFieldsValuesMatchForeignKeyFieldsValues() throws IllegalStateException {
        if(this.getWarehouse() != null && this.getWarehouse().getId() != null && this.getId() != null && this.getId().getS_w_id() != null){
            if(!this.getWarehouse().getId().equals(this.getId().getS_w_id())){
                throw new IllegalStateException("Composite primary key values and foreign key values must be equals");
            }
        }
        if(this.getItem() != null && this.getItem().getId() != null && this.getId() != null && this.getId().getS_i_id() != null){
            if (!this.getItem().getId().equals(this.getId().getS_i_id())) {
                throw new IllegalStateException("Composite primary key values and foreign key values must be equals");
            }
        }
    }

    @Nullable
    public Item getItem() {
        return this.item;
    }

    /**
     * Sets the associated Item.
     * @param item The associated Item.
     * @throws IllegalStateException If Stock#getId() is {@literal null}.
     */
    public void setItem(Item item) throws IllegalStateException {
        if(this.getId() != null){
            this.item = item;
            if(this.item != null){
                this.getId().setS_i_id(this.item.getId());
            }
        }
        else {
            throw new IllegalStateException("Primary key is null");
        }
    }

    @Nullable
    public Warehouse getWarehouse() {
        return this.warehouse;
    }

    /**
     * Sets the associated Warehouse.
     * @param warehouse The associated Warehouse.
     * @throws IllegalStateException If Stock#getId() is {@literal null}.
     */
    public void setWarehouse(Warehouse warehouse) throws IllegalStateException {
        if(this.getId() != null){
            this.warehouse = warehouse;
            if(this.warehouse != null){
                this.getId().setS_w_id(this.warehouse.getId());
            }
        }
        else {
            throw new IllegalStateException("Primary key is null");
        }
    }

    public Integer getS_order_cnt() {
        return this.s_order_cnt;
    }

    public void setS_order_cnt(Integer s_order_cnt) {
        this.s_order_cnt = s_order_cnt;
    }

    public Integer getS_remote_cnt() {
        return this.s_remote_cnt;
    }

    public void setS_remote_cnt(Integer s_remote_cnt) {
        this.s_remote_cnt = s_remote_cnt;
    }

    public Integer getS_quantity() {
        return this.s_quantity;
    }

    public void setS_quantity(Integer s_quantity) {
        this.s_quantity = s_quantity;
    }

    public BigDecimal getS_ytd() {
        return this.s_ytd;
    }

    public void setS_ytd(BigDecimal s_ytd) {
        this.s_ytd = s_ytd;
    }

    public String getS_data() {
        return this.s_data;
    }

    public void setS_data(String s_data) {
        this.s_data = s_data;
    }

    public String getS_dist_01() {
        return this.s_dist_01;
    }

    public void setS_dist_01(String s_dist_01) {
        this.s_dist_01 = s_dist_01;
    }

    public String getS_dist_02() {
        return this.s_dist_02;
    }

    public void setS_dist_02(String s_dist_02) {
        this.s_dist_02 = s_dist_02;
    }

    public String getS_dist_03() {
        return this.s_dist_03;
    }

    public void setS_dist_03(String s_dist_03) {
        this.s_dist_03 = s_dist_03;
    }

    public String getS_dist_04() {
        return this.s_dist_04;
    }

    public void setS_dist_04(String s_dist_04) {
        this.s_dist_04 = s_dist_04;
    }

    public String getS_dist_05() {
        return this.s_dist_05;
    }

    public void setS_dist_05(String s_dist_05) {
        this.s_dist_05 = s_dist_05;
    }

    public String getS_dist_06() {
        return this.s_dist_06;
    }

    public void setS_dist_06(String s_dist_06) {
        this.s_dist_06 = s_dist_06;
    }

    public String getS_dist_07() {
        return this.s_dist_07;
    }

    public void setS_dist_07(String s_dist_07) {
        this.s_dist_07 = s_dist_07;
    }

    public String getS_dist_08() {
        return this.s_dist_08;
    }

    public void setS_dist_08(String s_dist_08) {
        this.s_dist_08 = s_dist_08;
    }

    public String getS_dist_09() {
        return this.s_dist_09;
    }

    public void setS_dist_09(String s_dist_09) {
        this.s_dist_09 = s_dist_09;
    }

    public String getS_dist_10() {
        return this.s_dist_10;
    }

    public void setS_dist_10(String s_dist_10) {
        this.s_dist_10 = s_dist_10;
    }

    @Nullable
    public List<OrderLine> getOrderLines() {
        return this.orderLines;
    }

    public void setOrderLines(List<OrderLine> orderLines) {
        this.orderLines = orderLines;
        if(this.orderLines != null){
            for(OrderLine ol : this.orderLines){
                ol.setStock(this);
            }
        }
    }

    @Override
    public String toString() {
        // If this method is called on a lazily fetched object, a query is performed.
        StringBuilder sb = new StringBuilder("\n***************** Stock ********************");
        if(this.getId() != null){
            sb.append("\n*       s_i_id = ").append(this.getId().getS_i_id())
                .append("\n*       s_w_id = ").append(this.getId().getS_w_id());
        }
        else {
            sb.append("\n*       s_i_id = null")
                .append("\n*       s_w_id = null");
        }
        sb.append("\n*   s_quantity = ").append(this.getS_quantity())
            .append("\n*        s_ytd = ").append(this.getS_ytd())
            .append("\n*  s_order_cnt = ").append(this.getS_order_cnt())
            .append("\n* s_remote_cnt = ").append(this.getS_remote_cnt())
            .append("\n*       s_data = ").append(this.getS_data())
            .append("\n*    s_dist_01 = ").append(this.getS_dist_01())
            .append("\n*    s_dist_02 = ").append(this.getS_dist_02())
            .append("\n*    s_dist_03 = ").append(this.getS_dist_03())
            .append("\n*    s_dist_04 = ").append(this.getS_dist_04())
            .append("\n*    s_dist_05 = ").append(this.getS_dist_05())
            .append("\n*    s_dist_06 = ").append(this.getS_dist_06())
            .append("\n*    s_dist_07 = ").append(this.getS_dist_07())
            .append("\n*    s_dist_08 = ").append(this.getS_dist_08())
            .append("\n*    s_dist_09 = ").append(this.getS_dist_09())
            .append("\n*    s_dist_10 = ").append(this.getS_dist_10())
            .append("\n**********************************************");
        return sb.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Stock))
            return false;
        Stock other = (Stock) o;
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
        return "Stock".hashCode();
    }
}
