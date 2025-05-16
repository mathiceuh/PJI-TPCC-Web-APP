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
public class DistrictPK implements Serializable {

    private Integer d_id;

    private Integer d_w_id;

    public DistrictPK(){}

    public DistrictPK(Integer d_id, Integer d_w_id) {
        this.setD_id(d_id);
        this.setD_w_id(d_w_id);
    }

    @Nullable
    public Integer getD_id() {
        return this.d_id;
    }

    public void setD_id(Integer d_id) {
        this.d_id = d_id;
    }

    @Nullable
    public Integer getD_w_id() {
        return this.d_w_id;
    }

    public void setD_w_id(Integer d_w_id) {
        this.d_w_id = d_w_id;
    }

    public DistrictPK getDeepCopy(){
        return new DistrictPK(this.getD_id(), this.getD_w_id());
    }

    @Override
    public String toString() {
        return new StringBuilder("\n******************** DistrictPK ********************")
            .append("\n*  d_id = ").append(this.getD_id())
            .append("\n*  d_w_id = ").append(this.getD_w_id())
            .append("\n**********************************************").toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DistrictPK))
            return false;
        DistrictPK other = (DistrictPK) o;
        return Objects.equals(this.getD_id(), other.getD_id()) && Objects.equals(this.getD_w_id(), other.getD_w_id());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}