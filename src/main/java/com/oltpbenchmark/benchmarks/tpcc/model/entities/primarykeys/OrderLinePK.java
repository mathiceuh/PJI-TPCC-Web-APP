/**
 * BSD 3-Clause License
 * Copyright (c) 2024, Anonymous Peer Review
 */

package com.oltpbenchmark.benchmarks.tpcc.model.entities.primarykeys;

import jakarta.annotation.Nullable;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class OrderLinePK implements Serializable {

    private Integer ol_number;

    private OorderPK oorderPK; // Reference for o_w_id, o_d_id and o_id columns

    public OrderLinePK() {}

    public OrderLinePK(Integer ol_number, OorderPK oorderPK) {
        this.setOl_number(ol_number);
        this.setOorderPK(oorderPK);
    }

    @Nullable
    public Integer getOl_number() {
        return this.ol_number;
    }

    public void setOl_number(Integer ol_number) {
        this.ol_number = ol_number;
    }

    @Nullable
    public OorderPK getOorderPK() {
        return this.oorderPK;
    }

    public void setOorderPK(OorderPK oorder) {
        this.oorderPK = oorder;
    }

    public OrderLinePK getDeepCopy() {
        // Integer are immutable so a copy of ol_number is useless.
        return new OrderLinePK(this.getOl_number(), this.getOorderPK() != null? this.getOorderPK().getDeepCopy() : null);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("\n******************** OrderLinePK ********************");
        sb.append("\n*  ol_number = ").append(this.getOl_number());
        if(this.getOorderPK() != null){
            sb.append("\n*  ol_o_id = ").append(this.getOorderPK().getO_id())
            .append("\n*  ol_d_id = ").append(this.getOorderPK().getO_d_id())
            .append("\n*  ol_w_id = ").append(this.getOorderPK().getO_w_id());
        }
        else {
            sb.append("\n*  ol_o_id = null")
                .append("\n*  ol_d_id = null")
                .append("\n*  ol_w_id = null");
        }
        sb.append("\n**********************************************");
        return sb.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof OrderLinePK))
            return false;
        OrderLinePK other = (OrderLinePK) o;
        return  Objects.equals(this.getOl_number(), other.getOl_number())
            && Objects.equals(this.getOorderPK(), other.getOorderPK());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}

