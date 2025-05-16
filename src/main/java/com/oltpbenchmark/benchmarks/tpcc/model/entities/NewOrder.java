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
import java.util.Objects;

@NamedQuery(name = "NewOrder.delivery.getOrderIdJPQL",
    query = "SELECT no " +
        "FROM NewOrder no " +
        "WHERE no.id.oorderPK.o_d_id = ?1 " +
        "AND no.id.oorderPK.o_w_id = ?2 " +
        "ORDER BY no.id.oorderPK.o_id"
)
@Entity
@Table(name = "new_order")
public class NewOrder extends AbstractEntityWithForeignKeyRelationship<OorderPK> implements Serializable {

    //#########################
    // The entity identifier
    //#########################

    @EmbeddedId
    private OorderPK id;

    @MapsId
    @JoinColumns({
        @JoinColumn(name="no_w_id", referencedColumnName="o_w_id"), // Column name : no_w_id
        @JoinColumn(name="no_d_id", referencedColumnName="o_d_id"), // Column name : no_d_id
        @JoinColumn(name="no_o_id", referencedColumnName="o_id") // Column name : no_o_id
    })
    @OneToOne(optional = false, fetch = FetchType.LAZY)
    private Oorder oorder; // FOREIGN KEY FROM oorder used to make the composite PRIMARY KEY

    public NewOrder(){
        this.id = new OorderPK();
    }

    public NewOrder(Oorder oorder){
        this();
        this.setOorder(oorder);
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
     * As the primary key can be modified directly via the instance returned by NewOrder#getId(),
     * this method checks that the values of the foreign key referenced in the primary key
     * match the values of the related fields in the relationship referenced in the primary key.
     * In particular, to guarantee consistency, this check must be triggered before the object is persisted in the database.
     * Note: For updates, no verification is required,
     * as the persistence provider must ensure that the primary key of a managed entity is not modified.
     * @throws IllegalStateException If the values do not match.
     */
    @Override
    protected void onPersistCheckIdFieldsValuesMatchForeignKeyFieldsValues() throws IllegalStateException {
        if(this.getOorder() != null && this.getOorder().getId() != null && this.getId() != null){
            if(!this.getOorder().getId().equals(this.getId())){
                throw new IllegalStateException("Composite primary key values and foreign key values must be equals");
            }
        }
    }

    @Nullable
    public Oorder getOorder() {
        return this.oorder;
    }

    /**
     * Sets the associated Oorder.
     * @param oorder The associated Oorder.
     * @throws IllegalStateException If NewOrder#getId() is {@literal null}.
     */
    public void setOorder(Oorder oorder) throws IllegalStateException {
        if(this.getId() != null){
            this.oorder = oorder;
            if(this.oorder != null){
                if(this.oorder.getId() != null){
                    this.getId().setO_id(this.oorder.getId().getO_id());
                    this.getId().setO_d_id(this.oorder.getId().getO_d_id());
                    this.getId().setO_w_id(this.oorder.getId().getO_w_id());
                }
                else{
                    this.getId().setO_id(null);
                    this.getId().setO_d_id(null);
                    this.getId().setO_w_id(null);
                }
            }
        }
        else {
            throw new IllegalStateException("Primary key is null");
        }
    }


    @Override
    public String toString() {
        // If this method is called on a lazily fetched object, a query is performed.
        StringBuilder sb = new StringBuilder("\n***************** NewOrder ********************");
        if(this.getId() != null){
            sb.append("\n*      no_w_id = ").append(this.getId().getO_w_id())
                .append("\n*      no_d_id = ").append(this.getId().getO_d_id())
                .append("\n*      no_o_id = ").append(this.getId().getO_id());
        }
        else {
            sb.append("\n*      no_w_id = null")
                .append("\n*      no_d_id = null")
                .append("\n*      no_o_id = null");
        }
        return sb.append("\n**********************************************").toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof NewOrder))
            return false;
        NewOrder other = (NewOrder) o;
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
        return "NewOrder".hashCode();
    }
}
