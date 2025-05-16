/**
 * BSD 3-Clause License
 * Copyright (c) 2024, Anonymous Peer Review
 */

package com.oltpbenchmark.benchmarks.tpcc.model.entities.primarykeys;

import jakarta.persistence.metamodel.SingularAttribute;
import jakarta.persistence.metamodel.StaticMetamodel;

@StaticMetamodel(StockPK.class)
public class StockPK_ {

    public static volatile SingularAttribute<StockPK, Integer> s_i_id;

    public static volatile SingularAttribute<StockPK, Integer> s_w_id;
}
