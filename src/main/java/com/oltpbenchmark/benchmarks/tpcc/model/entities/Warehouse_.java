/**
 * BSD 3-Clause License
 * Copyright (c) 2024, Anonymous Peer Review
 */

package com.oltpbenchmark.benchmarks.tpcc.model.entities;

import jakarta.persistence.metamodel.ListAttribute;
import jakarta.persistence.metamodel.SingularAttribute;
import jakarta.persistence.metamodel.StaticMetamodel;

import java.math.BigDecimal;

@StaticMetamodel(Warehouse.class)
public class Warehouse_ {

    public static volatile SingularAttribute<Warehouse, Integer> id;

    public static volatile SingularAttribute<Warehouse, BigDecimal> w_ytd;

    public static volatile SingularAttribute<Warehouse, Double> w_tax;

    public static volatile SingularAttribute<Warehouse, String> w_name;

    public static volatile SingularAttribute<Warehouse, String> w_street_1;

    public static volatile SingularAttribute<Warehouse, String> w_street_2;

    public static volatile SingularAttribute<Warehouse, String> w_city;

    public static volatile SingularAttribute<Warehouse, String> w_state;

    public static volatile SingularAttribute<Warehouse, String> w_zip;

    public static volatile ListAttribute<Warehouse, Stock> stocks;

    public static volatile ListAttribute<Warehouse, District> districts;
}
