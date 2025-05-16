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

import com.oltpbenchmark.benchmarks.tpcc.model.entities.primarykeys.OorderPK;
import jakarta.annotation.Nullable;
import jakarta.persistence.*;

import java.io.Serializable;
import java.sql.Timestamp;
import java.util.List;
import java.util.Objects;

@NamedQuery(name = "Oorder.orderstatus.getOrderDetailsJPQL",
    query = "SELECT o " +
        "FROM Oorder o " +
        "WHERE o.id.o_w_id = ?1 " +
        "AND o.id.o_d_id = ?2 " +
        "AND o.customer.id.c_id = ?3 " +
        "ORDER BY o.id.o_id DESC"
)
@Entity
@Table(name = "oorder")
public class Oorder extends AbstractEntityWithForeignKeyRelationship<OorderPK> implements Serializable {

    //#########################
    // The entity identifier
    //#########################

    @AttributeOverride(name = "o_id", column = @Column(name = "o_id"))
    @EmbeddedId
    private OorderPK id;

    // Mandatory to allow inserts and updates on the target column (o_c_id)
    // (Belong on Customer Foreign Key :insertable and updatable options must be set as false to avoid redundant column
    // with the primary key fields)
    // But the side effect of setting false does not allow changes (insert especially) on this column which is not
    // present in the primary key class.
    @Column(name = "o_c_id", nullable = false)
    private Integer o_c_id;

    @JoinColumns({
        @JoinColumn(name = "o_w_id", referencedColumnName = "c_w_id", insertable = false, updatable = false),
        @JoinColumn(name = "o_d_id", referencedColumnName = "c_d_id", insertable = false, updatable = false),
        @JoinColumn(name = "o_c_id", referencedColumnName = "c_id", insertable = false, updatable = false)
    })
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Customer customer; // FOREIGN KEY (c_w_id,c_d_id) FROM customer used to make the composite PRIMARY KEY

    //##################################################
    // Bi-directional relationships
    //##################################################

    @OneToMany(
        mappedBy = "oorder",
        cascade = CascadeType.REMOVE,
        orphanRemoval = true,
        fetch = FetchType.LAZY
    )
    private List<OrderLine> orderLines;

    /**
     * For reasons described in <a href="https://vladmihalcea.com/the-best-way-to-map-a-onetoone-relationship-with-jpa-and-hibernate/">Vlad Mihalcea's website</a>
     * To avoid Join or N+1 query it's better to not define Bidirectional relationship between Oorder and NewOrder.
     * Instead, it's possible to take benefit of their shared identifier to fetch new orders using the order id when really needed.
     */

    //###############
    // COLUMNS
    //###############

    @Column(name = "o_carrier_id")
    private Integer o_carrier_id;

    @Column(name = "o_ol_cnt", nullable = false)
    private Integer o_ol_cnt;

    @Column(name = "o_all_local", nullable = false)
    private Integer o_all_local;

    @Column(name = "o_entry_d", nullable = false)
    private Timestamp o_entry_d;

    public Oorder() {
        this.id = new OorderPK();
    }

    public Oorder(Integer o_id, Customer customer) {
        this();
        this.setO_id(o_id);
        this.setCustomer(customer);
    }

    @Override
    public OorderPK getId() {
        return this.id;
    }

    @Override
    public void setId(OorderPK id) {
        this.id = id;
    }

    /**
     * As the primary key can be modified directly via the instance returned by Oorder#getId(),
     * this method checks that the values of the foreign key referenced in the primary key
     * match the values of the related fields in the relationship referenced in the primary key.
     * In particular, to guarantee consistency, this check must be triggered before the object is persisted in the database.
     * Note: For updates, no verification is required,
     * as the persistence provider must ensure that the primary key of a managed entity is not modified.
     * @throws IllegalStateException If the values do not match.
     */
    @Override
    protected void onPersistCheckIdFieldsValuesMatchForeignKeyFieldsValues() throws IllegalStateException {
        if(this.getCustomer() != null
            && this.getCustomer().getId() != null && this.getCustomer().getId().getDistrictPK() != null
            && this.getCustomer().getId().getDistrictPK().getD_id() != null && this.getCustomer().getId().getDistrictPK().getD_w_id() != null
            && this.getId() != null && this.getId().getO_d_id() != null && this.getId().getO_w_id() != null){

            if(!this.getCustomer().getId().getDistrictPK().getD_w_id().equals(this.getId().getO_w_id()) || !this.getCustomer().getId().getDistrictPK().getD_id().equals(this.getId().getO_d_id())){
                throw new IllegalStateException("Composite primary key values and foreign key values must be equals");
            }
        }
    }

    @Nullable
    public Integer getO_id() {
        if(this.getId() != null)
            return this.getId().getO_id();
        else
            return null;
    }

    /**
     * Sets the order's specific identifier.
     * @param o_id The order specific identifier.
     * @throws IllegalStateException If Oorder#getId() is {@literal null}.
     */
    public void setO_id(Integer o_id) throws IllegalStateException {
        if(this.getId() != null)
            this.getId().setO_id(o_id);
        else
            throw new IllegalStateException("Primary key is null");
    }

    @Nullable
    public Customer getCustomer() {
        return this.customer;
    }

    /**
     * Sets the associated Customer.
     * @param customer The associated Customer.
     * @throws IllegalStateException If Oorder#getId() is {@literal null}.
     */
    public void setCustomer(Customer customer) throws IllegalStateException {
        if(this.getId() != null){
            this.customer = customer;
            if(this.customer != null){
                if(this.customer.getId() != null && this.customer.getId().getDistrictPK() != null){
                    this.getId().setO_d_id(this.customer.getId().getDistrictPK().getD_id());
                    this.getId().setO_w_id(this.customer.getId().getDistrictPK().getD_w_id());
                }
                else {
                    this.getId().setO_d_id(null);
                    this.getId().setO_w_id(null);
                }
                this.o_c_id = this.customer.getC_id();
            }
        }
        else {
            throw new IllegalStateException("Primary key is null");
        }
    }

    public Integer getO_carrier_id() {
        return this.o_carrier_id;
    }

    public void setO_carrier_id(Integer o_carrier_id) {
        this.o_carrier_id = o_carrier_id;
    }


    public Integer getO_ol_cnt() {
        return this.o_ol_cnt;
    }

    public void setO_ol_cnt(Integer o_ol_cnt) {
        this.o_ol_cnt = o_ol_cnt;
    }


    public Integer getO_all_local() {
        return this.o_all_local;
    }

    public void setO_all_local(Integer o_all_local) {
        this.o_all_local = o_all_local;
    }


    public Timestamp getO_entry_d() {
        return this.o_entry_d;
    }

    public void setO_entry_d(Timestamp o_entry_d) {
        this.o_entry_d = o_entry_d;
    }

    @Nullable
    public List<OrderLine> getOrderLines() {
        return this.orderLines;
    }

    public void setOrderLines(List<OrderLine> orderLines) {
        this.orderLines = orderLines;
        if(this.orderLines != null){
            for(OrderLine ol : this.orderLines){
                ol.setOorder(this);
            }
        }
    }

    @Override
    public String toString() {
        // If this method is called on a lazily fetched object, a query is performed.
        StringBuilder sb = new StringBuilder("\n***************** Oorder ********************");
        if(this.getId() != null){
            sb.append("\n*         o_id = ").append(this.getId().getO_id())
                .append("\n*       o_w_id = ").append(this.getId().getO_w_id())
                .append("\n*       o_d_id = ").append(this.getId().getO_d_id());
        }
        else {
            sb.append("\n*         o_id = null")
                .append("\n*       o_w_id = null")
                .append("\n*       o_d_id = null");
        }

        if(this.getCustomer() != null && this.getCustomer().getId() != null){
            sb.append("\n*       o_c_id = ").append(this.getCustomer().getId().getC_id());
        }
        else {
            sb.append("\n*       o_c_id = null");
        }
        sb.append("\n* o_carrier_id = ").append(this.getO_carrier_id())
            .append("\n*     o_ol_cnt = ").append(this.getO_ol_cnt())
            .append("\n*  o_all_local = ").append(this.getO_all_local())
            .append("\n*    o_entry_d = ").append(this.getO_entry_d())
            .append("\n**********************************************");
        return sb.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Oorder))
            return false;
        Oorder other = (Oorder) o;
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
        return "Oorder".hashCode();
    }
}
