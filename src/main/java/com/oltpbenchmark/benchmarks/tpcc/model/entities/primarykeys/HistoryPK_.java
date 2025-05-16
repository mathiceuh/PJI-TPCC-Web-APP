/**
 * BSD 3-Clause License
 * Copyright (c) 2024, Anonymous Peer Review
 */

package com.oltpbenchmark.benchmarks.tpcc.model.entities.primarykeys;

import jakarta.persistence.metamodel.SingularAttribute;
import jakarta.persistence.metamodel.StaticMetamodel;

import java.sql.Timestamp;

@StaticMetamodel(HistoryPK.class)
public class HistoryPK_ {

    public static volatile SingularAttribute<HistoryPK, CustomerPK> customerPK;

    public static volatile SingularAttribute<HistoryPK, Timestamp> h_date;

    public static volatile SingularAttribute<HistoryPK, String> h_data;
}
