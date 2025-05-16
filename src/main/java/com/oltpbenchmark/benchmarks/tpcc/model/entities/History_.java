/**
 * BSD 3-Clause License
 * Copyright (c) 2024, Anonymous Peer Review
 */

package com.oltpbenchmark.benchmarks.tpcc.model.entities;

import com.oltpbenchmark.benchmarks.tpcc.model.entities.primarykeys.HistoryPK;
import jakarta.persistence.metamodel.SingularAttribute;
import jakarta.persistence.metamodel.StaticMetamodel;

import java.math.BigDecimal;

@StaticMetamodel(History.class)
public class History_ {

    public static volatile SingularAttribute<History, HistoryPK> id;

    public static volatile SingularAttribute<History, Customer> customer;

    public static volatile SingularAttribute<History, District> district;

    public static volatile SingularAttribute<History, BigDecimal> h_amount;
}
