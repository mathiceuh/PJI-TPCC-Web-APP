/**
 * BSD 3-Clause License
 * Copyright (c) 2024, Anonymous Peer Review
 */

package com.oltpbenchmark.benchmarks.tpcc.model.entities.primarykeys;

import jakarta.annotation.Nullable;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.sql.Timestamp;
import java.util.Objects;

/**
 * This class is required because Hibernate doesn't allow entities without id.
 */
@Embeddable
public class HistoryPK implements Serializable {

    private CustomerPK customerPK;

    private Timestamp h_date;

    private String h_data;

    public HistoryPK(){}

    public HistoryPK(CustomerPK customerPK, Timestamp h_date, String h_data){
        this.setCustomerPK(customerPK);
        this.setH_date(h_date);
        this.setH_data(h_data);
    }

    @Nullable
    public CustomerPK getCustomerPK() {
        return this.customerPK;
    }

    public void setCustomerPK(CustomerPK customerPK) {
        this.customerPK = customerPK;
    }

    @Nullable
    public Timestamp getH_date() {
        return this.h_date;
    }

    public void setH_date(Timestamp h_date) {
        this.h_date = h_date;
    }

    @Nullable
    public String getH_data() {
        return this.h_data;
    }

    public void setH_data(String h_data) {
        this.h_data = h_data;
    }

    public HistoryPK getDeepCopy() {
        // String are immutable so a copy of h_data is useless.
        // Timestamp as well.
        return new HistoryPK(this.customerPK.getDeepCopy(), h_date, h_data);
    }

    @Override
    public String toString() {
         StringBuilder sb = new StringBuilder("\n******************** HistoryPK ********************");
            if(this.getCustomerPK() != null){
                sb.append("\n*  h_c_id = ").append(this.getCustomerPK().getC_id());
                if(this.getCustomerPK().getDistrictPK() != null){
                    sb.append("\n*  h_c_d_id = ").append(this.getCustomerPK().getDistrictPK().getD_id())
                        .append("\n*  h_c_w_id = ").append(this.getCustomerPK().getDistrictPK().getD_w_id());
                }
                else{
                    sb.append("\n*  h_c_d_id = null")
                        .append("\n*  h_c_w_id = null");
                }
            }
            else {
                sb.append("\n*  h_c_id = null")
                    .append("\n*  h_c_d_id = null")
                    .append("\n*  h_c_w_id = null");
            }
            sb.append("\n*  h_date = ").append(this.getH_date())
                .append("\n*  h_data = ").append(this.getH_data());
        return sb.append("\n**********************************************").toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof HistoryPK))
            return false;
        HistoryPK other = (HistoryPK) o;
        return Objects.equals(this.getCustomerPK(), other.getCustomerPK())
            && Objects.equals(this.getH_date(), other.getH_date())
            && Objects.equals(this.getH_data(), other.getH_data());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}

