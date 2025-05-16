/**
 * BSD 3-Clause License
 * Copyright (c) 2024, Anonymous Peer Review
 */

package com.oltpbenchmark.benchmarks.tpcc.model.entities;

import com.oltpbenchmark.benchmarks.tpcc.model.entities.primarykeys.OrderLinePK;
import jakarta.persistence.metamodel.SingularAttribute;
import jakarta.persistence.metamodel.StaticMetamodel;

import java.math.BigDecimal;
import java.sql.Timestamp;

@StaticMetamodel(OrderLine.class)
public class OrderLine_ {

    public static volatile SingularAttribute<OrderLine, OrderLinePK> id;

    public static volatile SingularAttribute<OrderLine, Oorder> oorder;

    public static volatile SingularAttribute<OrderLine, Stock> stock;

    public static volatile SingularAttribute<OrderLine, Integer> ol_quantity;

    public static volatile SingularAttribute<OrderLine, Timestamp> ol_delivery_d;

    public static volatile SingularAttribute<OrderLine, BigDecimal> ol_amount;

    public static volatile SingularAttribute<OrderLine, String> ol_dist_info;
}
