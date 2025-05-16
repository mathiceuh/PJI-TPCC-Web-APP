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
public class CustomerPK implements Serializable {

    private Integer c_id;

    private DistrictPK districtPK; // Reference for c_w_id and c_d_id columns

    public CustomerPK(){}

    public CustomerPK(Integer c_id, DistrictPK districtPK) {
        this.setC_id(c_id);
        this.setDistrictPK(districtPK);
    }

    @Nullable
    public Integer getC_id() {
        return this.c_id;
    }

    public void setC_id(Integer c_id) {
        this.c_id = c_id;
    }

    @Nullable
    public DistrictPK getDistrictPK() {
        return this.districtPK;
    }

    public void setDistrictPK(DistrictPK districtPK) {
        this.districtPK = districtPK;
    }

    public CustomerPK getDeepCopy() {
        // Integer are immutable so a copy of c_id is useless.
        return new CustomerPK(this.getC_id(), this.getDistrictPK() != null ? this.getDistrictPK().getDeepCopy() : null);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("\n******************** CustomerPK ********************")
            .append("\n*  c_id = ").append(this.getC_id());
        if(this.getDistrictPK() != null){
            sb.append("\n*  c_d_id = ").append(this.getDistrictPK().getD_id())
                .append("\n*  c_w_id = ").append(this.getDistrictPK().getD_w_id());
        }
        else {
            sb.append("\n*  c_d_id = null")
                .append("\n*  c_w_id = null");
        }
        sb.append("\n**********************************************");
        return sb.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CustomerPK))
            return false;
        CustomerPK other = (CustomerPK) o;
        return Objects.equals(this.getC_id(), other.getC_id()) && Objects.equals(this.getDistrictPK(), other.getDistrictPK());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}

