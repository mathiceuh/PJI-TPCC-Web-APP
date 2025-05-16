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

import com.oltpbenchmark.benchmarks.tpcc.model.entities.primarykeys.CustomerPK;
import jakarta.annotation.Nullable;
import jakarta.persistence.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;
import java.util.Objects;

@NamedQuery(name = "Customer.shared.getCustomerByNameJPQL",
    query = "SELECT c " +
        "FROM Customer c " +
        "WHERE c.id.districtPK.d_w_id = ?1 " +
        "AND c.id.districtPK.d_id = ?2 " +
        "AND c.c_last = ?3 " +
        "ORDER BY c.c_first"
)
@Entity
@Table(name = "customer")
public class Customer extends AbstractEntityWithForeignKeyRelationship<CustomerPK> implements Serializable {

    //###############
    // PRIMARY KEY
    //###############
    @AttributeOverride(name = "c_id", column = @Column(name = "c_id"))
    @EmbeddedId
    private CustomerPK id;

    @MapsId("districtPK")
    @JoinColumns({
        @JoinColumn(name = "c_d_id", referencedColumnName = "d_id"), // Column name : c_d_id
        @JoinColumn(name = "c_w_id", referencedColumnName = "d_w_id") // Column name : c_w_id
    })
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private District district; // FOREIGN KEY FROM district used to make the composite PRIMARY KEY

    //##################################################
    // Bi-directional relationships
    //##################################################

    @OneToMany(
        mappedBy = "customer",
        cascade = CascadeType.REMOVE,
        orphanRemoval = true,
        fetch = FetchType.LAZY
    )
    private List<Oorder> orders;

    @OneToMany(
        mappedBy = "customer",
        cascade = CascadeType.REMOVE,
        orphanRemoval = true,
        fetch = FetchType.LAZY
    )
    private List<History> histories;

    //###############
    // COLUMNS
    //###############

    @Column(name = "c_payment_cnt")
    private Integer c_payment_cnt;

    @Column(name = "c_delivery_cnt")
    private Integer c_delivery_cnt;

    @Column(name = "c_since")
    private Timestamp c_since;

    @Column(name = "c_discount")
    private Float c_discount;

    @Column(name = "c_credit_lim")
    private BigDecimal c_credit_lim;

    @Column(name = "c_balance")
    private BigDecimal c_balance;

    @Column(name = "c_ytd_payment")
    private BigDecimal c_ytd_payment;

    @Column(name = "c_credit")
    private String c_credit;

    @Column(name = "c_last")
    private String c_last;

    @Column(name = "c_first")
    private String c_first;

    @Column(name = "c_street_1")
    private String c_street_1;

    @Column(name = "c_street_2")
    private String c_street_2;

    @Column(name = "c_city")
    private String c_city;

    @Column(name = "c_state")
    private String c_state;

    @Column(name = "c_zip")
    private String c_zip;

    @Column(name = "c_phone")
    private String c_phone;

    @Column(name = "c_middle")
    private String c_middle;

    @Column(name = "c_data")
    private String c_data;

    public Customer() {
        this.id = new CustomerPK();
    }

    public Customer(Integer c_id, District district) {
        this();
        this.setC_id(c_id);
        this.setDistrict(district);
    }

    @Nullable
    public Integer getC_id() {
        if(this.getId() != null)
            return this.getId().getC_id();
        else
            return null;
    }

    /**
     * Sets the customer's specific identifier.
     * @param c_id The customer specific identifier.
     * @throws IllegalStateException If Customer#getId() is {@literal null}.
     */
    public void setC_id(Integer c_id) throws IllegalStateException {
        if(this.getId() != null)
            this.getId().setC_id(c_id);
        else
            throw new IllegalStateException("Primary key is null");
    }

    @Nullable
    public District getDistrict() {
        return this.district;
    }

    /**
     * Sets the associated District.
     * @param district The associated District.
     * @throws IllegalStateException If Customer#getId() is {@literal null}.
     */
    public void setDistrict(District district) throws IllegalStateException {
        if(this.getId() != null){
            this.district = district;
            if(this.district != null){
                this.getId().setDistrictPK(district.getId() != null ? district.getId().getDeepCopy() : null );
            }
        }
        else {
            throw new IllegalStateException("Primary key is null");
        }
    }

    @Override
    public CustomerPK getId() {
        return this.id;
    }

    @Override
    public void setId(CustomerPK id) {
        this.id = id;
    }

    /**
     * As the primary key can be modified directly via the instance returned by Customer#getId(),
     * this method checks that the values of the foreign key referenced in the primary key
     * match the values of the related fields in the relationship referenced in the primary key.
     * In particular, to guarantee consistency, this check must be triggered before the object is persisted in the database.
     * Note: For updates, no verification is required,
     * as the persistence provider must ensure that the primary key of a managed entity is not modified.
     * @throws IllegalStateException If the values do not match.
     */
    @Override
    protected void onPersistCheckIdFieldsValuesMatchForeignKeyFieldsValues() throws IllegalStateException {
        if(this.getDistrict() != null && this.getDistrict().getId() != null && this.getId() != null && this.getId().getDistrictPK() != null){
            if(!this.getDistrict().getId().equals(this.getId().getDistrictPK())){
                throw new IllegalStateException("Composite primary key values and foreign key values must be equals");
            }
        }
    }

    public Integer getC_payment_cnt() {
        return this.c_payment_cnt;
    }

    public void setC_payment_cnt(Integer c_payment_cnt) {
        this.c_payment_cnt = c_payment_cnt;
    }

    public Integer getC_delivery_cnt() {
        return this.c_delivery_cnt;
    }

    public void setC_delivery_cnt(Integer c_delivery_cnt) {
        this.c_delivery_cnt = c_delivery_cnt;
    }

    public Timestamp getC_since() {
        return this.c_since;
    }

    public void setC_since(Timestamp c_since) {
        this.c_since = c_since;
    }

    public Float getC_discount() {
        return this.c_discount;
    }

    public void setC_discount(Float c_discount) {
        this.c_discount = c_discount;
    }

    public BigDecimal getC_credit_lim() {
        return this.c_credit_lim;
    }

    public void setC_credit_lim(BigDecimal c_credit_lim) {
        this.c_credit_lim = c_credit_lim;
    }

    public BigDecimal getC_balance() {
        return this.c_balance;
    }

    public void setC_balance(BigDecimal c_balance) {
        this.c_balance = c_balance;
    }

    public BigDecimal getC_ytd_payment() {
        return this.c_ytd_payment;
    }

    public void setC_ytd_payment(BigDecimal c_ytd_payment) {
        this.c_ytd_payment = c_ytd_payment;
    }

    public String getC_credit() {
        return this.c_credit;
    }

    public void setC_credit(String c_credit) {
        this.c_credit = c_credit;
    }

    public String getC_last() {
        return this.c_last;
    }

    public void setC_last(String c_last) {
        this.c_last = c_last;
    }

    public String getC_first() {
        return this.c_first;
    }

    public void setC_first(String c_first) {
        this.c_first = c_first;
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

    public String getC_middle() {
        return this.c_middle;
    }

    public void setC_middle(String c_middle) {
        this.c_middle = c_middle;
    }

    public String getC_data() {
        return this.c_data;
    }

    public void setC_data(String c_data) {
        this.c_data = c_data;
    }

    @Nullable
    public List<Oorder> getOrders() {
        return this.orders;
    }

    public void setOrders(List<Oorder> orders) {
        this.orders = orders;
        if(this.orders != null){
            for(Oorder oorder : this.orders){
                oorder.setCustomer(this);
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
                history.setCustomer(this);
            }
        }
    }

    @Override
    public String toString() {
        // If this method is called on a lazily fetched object, a query is performed.
        StringBuilder sb = new StringBuilder("\n***************** Customer ********************");
        sb.append("\n*           c_id = ").append(this.getC_id());
        if(this.getId() != null && this.getId().getDistrictPK() != null){
            sb.append("\n*         c_d_id = ").append(this.getId().getDistrictPK().getD_id())
                .append("\n*         c_w_id = ").append(this.getId().getDistrictPK().getD_w_id());
        }
        else {
            sb.append("\n*         c_d_id = null")
                .append("\n*         c_w_id = null");
        }
        sb.append("\n*     c_discount = ").append(this.getC_discount())
            .append("\n*       c_credit = ").append(this.getC_credit())
            .append("\n*         c_last = ").append(this.getC_last())
            .append("\n*        c_first = ").append(this.getC_first())
            .append("\n*   c_credit_lim = ").append(this.getC_credit_lim())
            .append("\n*      c_balance = ").append(this.getC_balance())
            .append("\n*  c_ytd_payment = ").append(this.getC_ytd_payment())
            .append("\n*  c_payment_cnt = ").append(this.getC_payment_cnt())
            .append("\n* c_delivery_cnt = ").append(this.getC_delivery_cnt())
            .append("\n*     c_street_1 = ").append(this.getC_street_1())
            .append("\n*     c_street_2 = ").append(this.getC_street_2())
            .append("\n*         c_city = ").append(this.getC_city())
            .append("\n*        c_state = ").append(this.getC_state())
            .append("\n*          c_zip = ").append(this.getC_zip())
            .append("\n*        c_phone = ").append(this.getC_phone())
            .append("\n*        c_since = ").append(this.getC_since())
            .append("\n*       c_middle = ").append(this.getC_middle())
            .append("\n*         c_data = ").append(this.getC_data())
            .append("\n**********************************************");
        return sb.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Customer))
            return false;
        Customer other = (Customer) o;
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
        return "Customer".hashCode();
    }
}
