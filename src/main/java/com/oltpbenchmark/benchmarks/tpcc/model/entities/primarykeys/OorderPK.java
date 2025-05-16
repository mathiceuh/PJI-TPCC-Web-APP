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
public class OorderPK implements Serializable {

    private Integer o_id;

    private Integer o_d_id;

    private Integer o_w_id;

    public OorderPK(){}

    public OorderPK(Integer o_id,Integer o_d_id,Integer o_w_id) {
        this.setO_id(o_id);
        this.setO_d_id(o_d_id);
        this.setO_w_id(o_w_id);
    }

    @Nullable
    public Integer getO_id() {
        return this.o_id;
    }

    public void setO_id(Integer o_id) {
        this.o_id = o_id;
    }

    @Nullable
    public Integer getO_d_id() {
        return this.o_d_id;
    }

    public void setO_d_id(Integer o_d_id) {
        this.o_d_id = o_d_id;
    }

    @Nullable
    public Integer getO_w_id() {
        return this.o_w_id;
    }

    public void setO_w_id(Integer o_w_id) {
        this.o_w_id = o_w_id;
    }

    public OorderPK getDeepCopy() {
        // Integer are immutable so a copy of o_id, o_w_id, o_d_id is useless.
        return new OorderPK(this.getO_id(), this.getO_d_id(), this.getO_w_id());
    }

    @Override
    public String toString() {
        return new StringBuilder("\n******************** OorderPK ********************")
            .append("\n*  o_id = ").append(this.getO_id())
            .append("\n*  o_d_id = ").append(this.getO_d_id())
            .append("\n*  o_w_id = ").append(this.getO_w_id())
            .append("\n**********************************************").toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof OorderPK))
            return false;
        OorderPK other = (OorderPK) o;
        return Objects.equals(this.getO_id(), other.getO_id())
            && Objects.equals(this.getO_d_id(), other.getO_d_id())
            && Objects.equals(this.getO_w_id(), other.getO_w_id());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
