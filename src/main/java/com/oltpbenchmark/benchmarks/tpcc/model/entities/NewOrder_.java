/**
 * BSD 3-Clause License
 * Copyright (c) 2024, Anonymous Peer Review
 */

package com.oltpbenchmark.benchmarks.tpcc.model.entities;

import com.oltpbenchmark.benchmarks.tpcc.model.entities.primarykeys.OorderPK;
import jakarta.persistence.metamodel.SingularAttribute;
import jakarta.persistence.metamodel.StaticMetamodel;

@StaticMetamodel(NewOrder.class)
public class NewOrder_ {

    public static volatile SingularAttribute<NewOrder, OorderPK> id;

    public static volatile SingularAttribute<NewOrder, Oorder> oorder;
}
