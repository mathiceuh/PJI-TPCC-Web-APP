/**
 * BSD 3-Clause License
 * Copyright (c) 2024, Anonymous Peer Review
 */

package com.oltpbenchmark.benchmarks.tpcc.model.entities;

import com.oltpbenchmark.benchmarks.tpcc.model.entities.primarykeys.OorderPK;
import jakarta.persistence.metamodel.ListAttribute;
import jakarta.persistence.metamodel.SingularAttribute;
import jakarta.persistence.metamodel.StaticMetamodel;

import java.sql.Timestamp;

@StaticMetamodel(Oorder.class)
public class Oorder_ {

    public static volatile SingularAttribute<Oorder, OorderPK> id;

    public static volatile SingularAttribute<Oorder, Integer> o_c_id;

    public static volatile SingularAttribute<Oorder, Customer> customer;

    public static volatile SingularAttribute<Oorder, Integer> o_carrier_id;

    public static volatile SingularAttribute<Oorder, Integer> o_ol_cnt;

    public static volatile SingularAttribute<Oorder, Integer> o_all_local;

    public static volatile SingularAttribute<Oorder, Timestamp> o_entry_d;

    public static volatile ListAttribute<Oorder,OrderLine> orderLines;
}
