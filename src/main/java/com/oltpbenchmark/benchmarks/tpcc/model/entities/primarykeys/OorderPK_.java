/**
 * BSD 3-Clause License
 * Copyright (c) 2024, Anonymous Peer Review
 */

package com.oltpbenchmark.benchmarks.tpcc.model.entities.primarykeys;

import jakarta.persistence.metamodel.SingularAttribute;
import jakarta.persistence.metamodel.StaticMetamodel;

@StaticMetamodel(OorderPK.class)
public class OorderPK_ {

    public static volatile SingularAttribute<OorderPK, Integer> o_id;

    public static volatile SingularAttribute<OorderPK, Integer> o_d_id;

    public static volatile SingularAttribute<OorderPK, Integer> o_w_id;
}
