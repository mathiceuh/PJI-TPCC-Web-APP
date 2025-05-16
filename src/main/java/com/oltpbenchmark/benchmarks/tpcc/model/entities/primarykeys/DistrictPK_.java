/**
 * BSD 3-Clause License
 * Copyright (c) 2024, Anonymous Peer Review
 */

package com.oltpbenchmark.benchmarks.tpcc.model.entities.primarykeys;

import jakarta.persistence.metamodel.SingularAttribute;
import jakarta.persistence.metamodel.StaticMetamodel;

@StaticMetamodel(DistrictPK_.class)
public class DistrictPK_ {

    public static volatile SingularAttribute<DistrictPK, Integer> d_id;

    public static volatile SingularAttribute<DistrictPK, Integer> d_w_id;
}
