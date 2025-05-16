/**
 * BSD 3-Clause License
 * Copyright (c) 2024, Anonymous Peer Review
 */

package com.oltpbenchmark.benchmarks.tpcc.model.entities;

import com.oltpbenchmark.benchmarks.tpcc.model.entities.primarykeys.CustomerPK;
import jakarta.persistence.metamodel.ListAttribute;
import jakarta.persistence.metamodel.SingularAttribute;
import jakarta.persistence.metamodel.StaticMetamodel;

import java.math.BigDecimal;
import java.sql.Timestamp;

@StaticMetamodel(Customer.class)
public class Customer_ {

    public static volatile SingularAttribute<Customer, CustomerPK> id;

    public static volatile SingularAttribute<Customer, District> district;

    public static volatile SingularAttribute<Customer, Integer> c_payment_cnt;

    public static volatile SingularAttribute<Customer, Integer> c_delivery_cnt;

    public static volatile SingularAttribute<Customer, Timestamp> c_since;

    public static volatile SingularAttribute<Customer, Float> c_discount;

    public static volatile SingularAttribute<Customer, BigDecimal> c_credit_lim;

    public static volatile SingularAttribute<Customer, BigDecimal> c_balance;

    public static volatile SingularAttribute<Customer, BigDecimal> c_ytd_payment;

    public static volatile SingularAttribute<Customer, String> c_credit;

    public static volatile SingularAttribute<Customer, String> c_last;

    public static volatile SingularAttribute<Customer, String> c_first;

    public static volatile SingularAttribute<Customer, String> c_street_1;

    public static volatile SingularAttribute<Customer, String> c_street_2;

    public static volatile SingularAttribute<Customer, String> c_city;

    public static volatile SingularAttribute<Customer, String> c_state;

    public static volatile SingularAttribute<Customer, String> c_zip;

    public static volatile SingularAttribute<Customer, String> c_phone;

    public static volatile SingularAttribute<Customer, String> c_middle;

    public static volatile SingularAttribute<Customer, String> c_data;

    public static volatile ListAttribute<Customer, Oorder> orders;

    public static volatile ListAttribute<Customer, History> histories;
}
