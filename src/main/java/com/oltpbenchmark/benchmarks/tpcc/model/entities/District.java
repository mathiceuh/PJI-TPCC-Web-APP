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

import com.oltpbenchmark.benchmarks.tpcc.model.entities.primarykeys.DistrictPK;
import jakarta.annotation.Nullable;
import jakarta.persistence.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "district")
public class District extends AbstractEntityWithForeignKeyRelationship<DistrictPK> implements Serializable {

    //#########################
    // The entity identifier
    //#########################

    @AttributeOverride(name="d_id", column=@Column(name = "d_id"))
    @EmbeddedId
    private DistrictPK id;

    @JoinColumn(name="d_w_id", referencedColumnName="w_id",insertable = false,updatable = false) // Column name : d_w_id
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Warehouse warehouse; // FOREIGN KEY FROM warehouse used to make the composite PRIMARY KEY

    //##################################################
    // Bi-directional relationships
    //##################################################

    @OneToMany(
        mappedBy = "district",
        cascade = CascadeType.REMOVE,
        orphanRemoval = true,
        fetch = FetchType.LAZY
    )
    private List<Customer> customers;

    @OneToMany(
        mappedBy = "district",
        cascade = CascadeType.REMOVE,
        orphanRemoval = true,
        fetch = FetchType.LAZY
    )
    private List<History> histories;

    //###############
    // COLUMNS
    //###############

    @Column(name = "d_next_o_id")
    private Integer d_next_o_id;

    @Column(name = "d_ytd")
    private BigDecimal d_ytd;

    @Column(name = "d_tax")
    private Float d_tax;

    @Column(name = "d_name")
    private String d_name;

    @Column(name = "d_street_1")
    private String d_street_1;

    @Column(name = "d_street_2")
    private String d_street_2;

    @Column(name = "d_city")
    private String d_city;

    @Column(name = "d_state")
    private String d_state;

    @Column(name = "d_zip")
    private String d_zip;

    public District(){
        this.id = new DistrictPK();
    }

    public District(Warehouse warehouse, int d_id){
        this();
        this.setD_id(d_id);
        this.setWarehouse(warehouse);
    }

    @Override
    public DistrictPK getId() {
        return this.id;
    }

    @Override
    public void setId(DistrictPK id) {
        this.id = id;
    }

    /**
     * As the primary key can be modified directly via the instance returned by District#getId(),
     * this method checks that the values of the foreign key referenced in the primary key
     * match the values of the related fields in the relationship referenced in the primary key.
     * In particular, to guarantee consistency, this check must be triggered before the object is persisted in the database.
     * Note: For updates, no verification is required,
     * as the persistence provider must ensure that the primary key of a managed entity is not modified.
     * @throws IllegalStateException If the values do not match.
     */
    @Override
    protected void onPersistCheckIdFieldsValuesMatchForeignKeyFieldsValues() throws IllegalStateException {
        if(this.getWarehouse() != null && this.getWarehouse().getId() != null && this.getId() != null && this.getId().getD_w_id() != null){
            if(!this.getWarehouse().getId().equals(this.getId().getD_w_id())){
                throw new IllegalStateException("Composite primary key values and foreign key values must be equals");
            }
        }
    }

    @Nullable
    public Warehouse getWarehouse() {
        return this.warehouse;
    }

    /**
     * Sets the associated Warehouse.
     * @param warehouse The associated Warehouse.
     * @throws IllegalStateException If District#getId() is {@literal null}.
     */
    public void setWarehouse(Warehouse warehouse) throws IllegalStateException {
        if(this.getId() != null){
            this.warehouse = warehouse;
            if(this.warehouse != null){
                this.getId().setD_w_id(this.warehouse.getId());
            }
        }
        else {
            throw new IllegalStateException("Primary key is null");
        }
    }

    @Nullable
    public Integer getD_id() {
        if(this.getId() != null)
            return this.getId().getD_id();
        else
            return null;
    }

    /**
     * Sets the district's specific identifier.
     * @param d_id The district specific identifier.
     * @throws IllegalStateException If District#getId() is {@literal null}.
     */
    public void setD_id(int d_id) throws IllegalStateException {
        if(this.getId() != null)
            this.getId().setD_id(d_id);
        else
            throw new IllegalStateException("Primary key is null");
    }

    public Integer getD_next_o_id() {
        return this.d_next_o_id;
    }

    public void setD_next_o_id(Integer d_next_o_id) {
        this.d_next_o_id = d_next_o_id;
    }

    public BigDecimal getD_ytd() {
        return this.d_ytd;
    }

    public void setD_ytd(BigDecimal d_ytd) {
        this.d_ytd = d_ytd;
    }

    public Float getD_tax() {
        return this.d_tax;
    }

    public void setD_tax(Float d_tax) {
        this.d_tax = d_tax;
    }

    public String getD_name() {
        return this.d_name;
    }

    public void setD_name(String d_name) {
        this.d_name = d_name;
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

    @Nullable
    public List<Customer> getCustomers() {
        return this.customers;
    }

    public void setCustomers(List<Customer> customers) {
        this.customers = customers;
        if(this.customers != null){
            for(Customer customer : this.customers){
                customer.setDistrict(this);
            }
        }
    }

    @Nullable
    public List<History> getHistories() {
        return this.histories;
    }

    public void setHistories(List<History> histories) {
        this.histories = histories;
        if(this.histories != null){
            for(History history : this.histories){
                history.setDistrict(this);
            }
        }
    }

    @Override
    public String toString() {
        // If this method is called on a lazily fetched object, a query will be performed.
        StringBuilder sb = new StringBuilder("\n***************** District ********************");
        if(this.getId() != null){
           sb.append("\n*        d_id = ").append(this.getId().getD_id())
               .append("\n*      d_w_id = ").append(this.getId().getD_w_id());
        }
        else {
            sb.append("\n*        d_id = null")
                .append("\n*      d_w_id = null");
        }
        sb.append("\n*       d_ytd = ").append(this.getD_ytd())
            .append("\n*       d_tax = ").append(this.getD_tax())
            .append("\n* d_next_o_id = ").append(this.getD_next_o_id())
            .append("\n*      d_name = ").append(this.getD_name())
            .append("\n*  d_street_1 = ").append(this.getD_street_1())
            .append("\n*  d_street_2 = ").append(this.getD_street_2())
            .append("\n*      d_city = ").append(this.getD_city())
            .append("\n*     d_state = ").append(this.getD_state())
            .append("\n*       d_zip = ").append(this.getD_zip())
            .append("\n**********************************************");
        return sb.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof District))
            return false;
        District other = (District) o;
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
        return "District".hashCode();
    }
}
