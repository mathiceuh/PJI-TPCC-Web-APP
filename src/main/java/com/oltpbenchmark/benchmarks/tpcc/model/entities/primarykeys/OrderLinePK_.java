/**
 * BSD 3-Clause License
 * Copyright (c) 2024, Anonymous Peer Review
 */

package com.oltpbenchmark.benchmarks.tpcc.model.entities.primarykeys;

import jakarta.persistence.metamodel.SingularAttribute;
import jakarta.persistence.metamodel.StaticMetamodel;

@StaticMetamodel(OrderLinePK.class)
public class OrderLinePK_ {

    public static volatile SingularAttribute<OrderLinePK, Integer> ol_number;

    public static volatile SingularAttribute<OrderLinePK, OorderPK> oorderPK;
}
