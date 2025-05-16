/**
 * BSD 3-Clause License
 * Copyright (c) 2024, Anonymous Peer Review
 */

package com.oltpbenchmark.benchmarks.tpcc.model.entities;

import com.oltpbenchmark.benchmarks.tpcc.model.entities.primarykeys.StockPK;
import jakarta.persistence.metamodel.ListAttribute;
import jakarta.persistence.metamodel.SingularAttribute;
import jakarta.persistence.metamodel.StaticMetamodel;

import java.math.BigDecimal;

@StaticMetamodel(Stock.class)
public class Stock_ {

    public static volatile SingularAttribute<Stock, StockPK> id;

    public static volatile SingularAttribute<Stock, Item> item;

    public static volatile SingularAttribute<Stock, Warehouse> warehouse;

    public static volatile SingularAttribute<Stock, Integer> s_order_cnt;

    public static volatile SingularAttribute<Stock, Integer> s_remote_cnt;

    public static volatile SingularAttribute<Stock, Integer> s_quantity;

    public static volatile SingularAttribute<Stock, BigDecimal> s_ytd;

    public static volatile SingularAttribute<Stock, String> s_data;

    public static volatile SingularAttribute<Stock, String> s_dist_01;

    public static volatile SingularAttribute<Stock, String> s_dist_02;

    public static volatile SingularAttribute<Stock, String> s_dist_03;

    public static volatile SingularAttribute<Stock, String> s_dist_04;

    public static volatile SingularAttribute<Stock, String> s_dist_05;

    public static volatile SingularAttribute<Stock, String> s_dist_06;

    public static volatile SingularAttribute<Stock, String> s_dist_07;

    public static volatile SingularAttribute<Stock, String> s_dist_08;

    public static volatile SingularAttribute<Stock, String> s_dist_09;

    public static volatile SingularAttribute<Stock, String> s_dist_10;

    public static volatile ListAttribute<Stock, OrderLine> orderLines;
}
