/**
 * BSD 3-Clause License
 * Copyright (c) 2024, Anonymous Peer Review
 */

package com.oltpbenchmark.benchmarks.tpcc.model.entities.primarykeys;

import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class NewOrderPK implements Serializable {

    private OorderPK oorderPK;

    public NewOrderPK(){}

    public NewOrderPK(OorderPK oorderPK){
        this.setOorderPK(oorderPK);
    }

    public OorderPK getOorderPK() {
        return this.oorderPK;
    }

    public void setOorderPK(OorderPK oorderPK) {
        this.oorderPK = oorderPK;
    }

    public NewOrderPK getDeepCopy() {
        return new NewOrderPK(this.oorderPK.getDeepCopy());
    }

    @Override
    public String toString() {
        return ("\n******************** NewOrderPK ********************"
            + "\n*  no_o_id = " + this.oorderPK.getO_id()
            + "\n*  no_w_id = " + this.oorderPK.getO_w_id()
            + "\n*  no_d_id = " + this.oorderPK.getO_d_id()
            + "\n**********************************************");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof NewOrderPK))
            return false;
        NewOrderPK other = (NewOrderPK) o;
        return Objects.equals(this.oorderPK,other.getOorderPK());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
