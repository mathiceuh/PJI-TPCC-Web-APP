/**
 * BSD 3-Clause License
 * Copyright (c) 2024, Anonymous Peer Review
 */

package com.oltpbenchmark.benchmarks.tpcc.model.entities;

import com.oltpbenchmark.benchmarks.tpcc.model.entities.primarykeys.DistrictPK;

import jakarta.persistence.metamodel.ListAttribute;
import jakarta.persistence.metamodel.SingularAttribute;
import jakarta.persistence.metamodel.StaticMetamodel;

import java.math.BigDecimal;

@StaticMetamodel(District.class)
public class District_ {

    public static volatile SingularAttribute<District, DistrictPK> id;

    public static volatile SingularAttribute<District, Warehouse> warehouse;

    public static volatile SingularAttribute<District, Integer> d_next_o_id;

    public static volatile SingularAttribute<District, BigDecimal> d_ytd;

    public static volatile SingularAttribute<District, Float> d_tax;

    public static volatile SingularAttribute<District, String> d_name;

    public static volatile SingularAttribute<District, String> d_street_1;

    public static volatile SingularAttribute<District, String> d_street_2;

    public static volatile SingularAttribute<District, String> d_city;

    public static volatile SingularAttribute<District, String> d_state;

    public static volatile SingularAttribute<District, String> d_zip;

    public static volatile ListAttribute<District, Customer> customers;

    public static volatile ListAttribute<District, History> histories;
}
