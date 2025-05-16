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
public class StockPK implements Serializable {

    private Integer s_i_id;

    private Integer s_w_id;

    public StockPK(){}

    public StockPK(Integer s_i_id, Integer s_w_id) {
        this.setS_i_id(s_i_id);
        this.setS_w_id(s_w_id);
    }

    @Nullable
    public Integer getS_i_id() {
        return this.s_i_id;
    }

    public void setS_i_id(Integer s_i_id) {
        this.s_i_id = s_i_id;
    }

    @Nullable
    public Integer getS_w_id() {
        return this.s_w_id;
    }

    public void setS_w_id(Integer s_w_id) {
        this.s_w_id = s_w_id;
    }

    public StockPK getDeepCopy() {
        // Integer are immutable so a copy of s_i_id, s_w_id is useless.
        return new StockPK(this.getS_i_id(), this.getS_w_id());
    }

    @Override
    public String toString() {
        return new StringBuilder("\n******************** StockPK ********************")
            .append("\n*  s_i_id = ").append(this.getS_i_id())
            .append("\n*  s_w_id = ").append(this.getS_w_id())
            .append("\n**********************************************").toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof StockPK))
            return false;
        StockPK other = (StockPK) o;
        return Objects.equals(this.getS_i_id(), other.getS_i_id()) && Objects.equals(this.getS_w_id(), other.getS_w_id());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}