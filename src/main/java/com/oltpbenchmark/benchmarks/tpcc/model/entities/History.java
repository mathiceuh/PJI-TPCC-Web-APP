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

import com.oltpbenchmark.benchmarks.tpcc.model.entities.primarykeys.HistoryPK;
import jakarta.annotation.Nullable;
import jakarta.persistence.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.Objects;

@Entity
@Table(name = "history")
public class History extends AbstractEntityWithForeignKeyRelationship<HistoryPK> implements Serializable {

    //#########################
    // The entity identifier
    //#########################
    // This key is not defined in the TPC-C spec but Hibernate expect that entities have an id so these columns are
    // chosen to make an unique id.
    //###############

    @AttributeOverrides({
        @AttributeOverride(name = "h_date", column = @Column(name = "h_date")),
        @AttributeOverride(name = "h_data", column = @Column(name = "h_data"))
    })
    @EmbeddedId
    private HistoryPK id;

    @MapsId("customerPK")
    @JoinColumns({
        @JoinColumn(name="h_c_w_id", referencedColumnName="c_w_id"), // Column name : h_c_w_id
        @JoinColumn(name="h_c_d_id", referencedColumnName="c_d_id"), // Column name : h_c_d_id
        @JoinColumn(name="h_c_id", referencedColumnName="c_id"), // Column name : h_c_id
    })
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Customer customer; // FOREIGN KEY FROM customer used to make the composite PRIMARY KEY

    //###############
    // COLUMNS
    //###############

    @JoinColumns({
        @JoinColumn(name="h_w_id", referencedColumnName="d_w_id"), // Column name : h_w_id
        @JoinColumn(name="h_d_id", referencedColumnName="d_id"), // Column name : h_d_id
    })
    @ManyToOne(fetch = FetchType.LAZY)
    private District district;

    @Column(name = "h_amount")
    private BigDecimal h_amount;

    public History(){
        this.id = new HistoryPK();
    }

    public History(Customer customer, Timestamp h_date, String h_data){
        this();
        this.setCustomer(customer);
        this.setH_date(h_date);
        this.setH_data(h_data);
    }

    @Override
    public HistoryPK getId() {
        return this.id;
    }

    @Override
    public void setId(HistoryPK id) {
        this.id = id;
    }

    /**
     * As the primary key can be modified directly via the instance returned by History#getId(),
     * this method checks that the values of the foreign key referenced in the primary key
     * match the values of the related fields in the relationship referenced in the primary key.
     * In particular, to guarantee consistency, this check must be triggered before the object is persisted in the database.
     * Note: For updates, no verification is required,
     * as the persistence provider must ensure that the primary key of a managed entity is not modified.
     * @throws IllegalStateException If the values do not match.
     */
    @Override
    protected void onPersistCheckIdFieldsValuesMatchForeignKeyFieldsValues() throws IllegalStateException {
        if(this.getCustomer() != null && this.getCustomer().getId() != null && this.getId() != null && this.getId().getCustomerPK() != null){
            if(!this.getCustomer().getId().equals(this.getId().getCustomerPK())){
                throw new IllegalStateException("Composite primary key values and foreign key values must be equals");
            }
        }
    }

    @Nullable
    public Customer getCustomer() {
        return this.customer;
    }

    /**
     * Sets the associated Customer.
     * @param customer The associated Customer.
     * @throws IllegalStateException If History#getId() is {@literal null}.
     */
    public void setCustomer(Customer customer) throws IllegalStateException {
        if(this.getId() != null){
            this.customer = customer;
            if(this.customer != null){
                this.getId().setCustomerPK(this.customer.getId() != null ? this.customer.getId().getDeepCopy() : null);
            }
        }
        else {
            throw new IllegalStateException("Primary key is null");
        }
    }

    public void setH_date(Timestamp h_date) {
        this.id.setH_date(h_date);
    }

    public void setH_data(String h_data) {
        this.id.setH_data(h_data);
    }

    @Nullable
    public District getDistrict() {
        return this.district;
    }

    public void setDistrict(District district) {
        this.district = district;
    }

    public BigDecimal getH_amount() {
        return this.h_amount;
    }

    public void setH_amount(BigDecimal h_amount) {
        this.h_amount = h_amount;
    }

    @Override
    public String toString() {
        // If this method is called on a lazily fetched object, a query will be performed.
        StringBuilder sb = new StringBuilder("\n***************** History ********************");
        if(this.getId() !=null && this.getId().getCustomerPK() != null){
            sb.append("\n*   h_c_id = ").append(this.getId().getCustomerPK().getC_id());
            if(this.getId().getCustomerPK().getDistrictPK() != null){
                sb.append("\n* h_c_d_id = ").append(this.getId().getCustomerPK().getDistrictPK().getD_id())
                .append("\n* h_c_w_id = ").append(this.getId().getCustomerPK().getDistrictPK().getD_w_id());
            }
            else {
                sb.append("\n* h_c_d_id = null")
                    .append("\n* h_c_w_id = null");
            }
        }
        else {
            sb.append("\n*   h_c_id = null")
                .append("\n* h_c_d_id = null")
                .append("\n* h_c_w_id = null");
        }
        if(this.getDistrict() != null && this.getDistrict().getId() != null){
            sb.append("\n*   h_d_id = ").append(this.getDistrict().getId().getD_id())
                .append("\n*   h_w_id = ").append(this.getDistrict().getId().getD_w_id());
        }
        else {
            sb.append("\n*   h_d_id = null")
                .append("\n*   h_w_id = null");

        }
        sb.append("\n*   h_date = ").append(this.getId().getH_date())
            .append("\n* h_amount = ").append(this.getH_amount())
            .append("\n*   h_data = ").append(this.getId().getH_data())
            .append("\n**********************************************");
        return sb.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof History))
            return false;
        History other = (History) o;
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
        return "History".hashCode();
    }
}
