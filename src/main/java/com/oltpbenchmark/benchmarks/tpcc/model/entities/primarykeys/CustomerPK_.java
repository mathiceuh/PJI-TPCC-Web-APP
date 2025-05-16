/**
 * BSD 3-Clause License
 * Copyright (c) 2024, Anonymous Peer Review
 */

package com.oltpbenchmark.benchmarks.tpcc.model.entities.primarykeys;

import jakarta.persistence.metamodel.SingularAttribute;
import jakarta.persistence.metamodel.StaticMetamodel;

@StaticMetamodel(CustomerPK.class)
public class CustomerPK_ {
    public static volatile SingularAttribute<CustomerPK, Integer> c_id;

    public static volatile SingularAttribute<CustomerPK, DistrictPK> districtPK;
}
