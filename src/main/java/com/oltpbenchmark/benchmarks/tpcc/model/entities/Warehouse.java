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

import jakarta.annotation.Nullable;
import jakarta.persistence.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "warehouse")
public class Warehouse extends AbstractEntity<Integer> implements Serializable {

    //#########################
    // The entity identifier
    //#########################

    @Id
    @Column(name = "w_id", nullable = false)
    private Integer id; // PRIMARY KEY

    //##################################################
    // Bi-directional relationships
    //##################################################

    @OneToMany(
        mappedBy = "warehouse",
        cascade = CascadeType.REMOVE,
        orphanRemoval = true,
        fetch = FetchType.LAZY
    )
    private List<District> districts;

    @OneToMany(
        mappedBy = "warehouse",
        cascade = CascadeType.REMOVE,
        orphanRemoval = true,
        fetch = FetchType.LAZY
    )
    private List<Stock> stocks;

    //###############
    // COLUMNS
    //###############

    @Column(name = "w_ytd")
    private BigDecimal w_ytd;

    @Column(name = "w_tax")
    private Double w_tax;

    @Column(name = "w_name")
    private String w_name;

    @Column(name = "w_street_1")
    private String w_street_1;

    @Column(name = "w_street_2")
    private String w_street_2;

    @Column(name = "w_city")
    private String w_city;

    @Column(name = "w_state")
    private String w_state;

    @Column(name = "w_zip")
    private String w_zip;

    public Warehouse(){}

    public Warehouse(Integer id){
        this.id = id;
    }

    @Nullable
    @Override
    public Integer getId() {
        return this.id;
    }

    /**
     * Sets the entity id.
     * @param id The warehouse id.
     */
    @Override
    public void setId(Integer id){
        this.id = id;
    }

    public BigDecimal getW_ytd() {
        return this.w_ytd;
    }

    public void setW_ytd(BigDecimal w_ytd) {
        this.w_ytd = w_ytd;
    }

    public Double getW_tax() {
        return this.w_tax;
    }

    public void setW_tax(Double w_tax) {
        this.w_tax = w_tax;
    }

    public String getW_name() {
        return this.w_name;
    }

    public void setW_name(String w_name) {
        this.w_name = w_name;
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

    @Nullable
    public List<District> getDistricts() {
        return this.districts;
    }

    public void setDistricts(List<District> districts) {
        this.districts = districts;
        if(this.districts != null){
            for(District district : this.districts){
                district.setWarehouse(this);
            }
        }
    }

    @Nullable
    public List<Stock> getStocks() {
        return this.stocks;
    }

    public void setStocks(List<Stock> stocks) {
        this.stocks = stocks;
        if(this.stocks != null){
            for(Stock stock : this.stocks){
                stock.setWarehouse(this);
            }
        }
    }

    @Override
    public String toString() {
        // If this method is called on a lazily fetched object, a query will be performed.
        return new StringBuilder("\n***************** Warehouse ********************")
        .append("\n*       w_id = ").append(this.getId())
        .append("\n*      w_ytd = ").append(this.getW_ytd())
        .append("\n*      w_tax = ").append(this.getW_tax())
        .append("\n*     w_name = ").append(this.getW_name())
        .append("\n* w_street_1 = ").append(this.getW_street_1())
        .append("\n* w_street_2 = ").append(this.getW_street_2())
        .append("\n*     w_city = ").append(this.getW_city())
        .append("\n*    w_state = ").append(this.getW_state())
        .append("\n*      w_zip = ").append(this.getW_zip())
        .append("\n**********************************************").toString();

    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Warehouse))
            return false;
        Warehouse other = (Warehouse) o;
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
        return "Warehouse".hashCode();
    }
}
