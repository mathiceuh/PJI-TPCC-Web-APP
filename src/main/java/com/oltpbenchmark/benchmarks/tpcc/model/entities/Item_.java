/**
 * BSD 3-Clause License
 * Copyright (c) 2024, Anonymous Peer Review
 */

package com.oltpbenchmark.benchmarks.tpcc.model.entities;

import jakarta.persistence.metamodel.ListAttribute;
import jakarta.persistence.metamodel.SingularAttribute;
import jakarta.persistence.metamodel.StaticMetamodel;

import java.math.BigDecimal;

@StaticMetamodel(Item.class)
public class Item_ {

    public static volatile SingularAttribute<Item, Integer> id;

    public static volatile SingularAttribute<Item, Integer> i_im_id;

    public static volatile SingularAttribute<Item, BigDecimal> i_price;

    public static volatile SingularAttribute<Item, String> i_name;

    public static volatile SingularAttribute<Item, String> i_data;

    public static volatile ListAttribute<Item, Stock> stocks;
}
