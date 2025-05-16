/**
 * BSD 3-Clause License
 * Copyright (c) 2024, Anonymous Peer Review
 */

package com.oltpbenchmark.benchmarks.tpcc.repository;

import com.oltpbenchmark.benchmarks.tpcc.model.entities.Oorder;
import com.oltpbenchmark.benchmarks.tpcc.model.entities.primarykeys.OorderPK;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface OorderRepository extends JpaRepository<Oorder, OorderPK> {

    @Query("SELECT o FROM Oorder o WHERE o.id.o_w_id=:warehouseId AND o.id.o_d_id=:districtId AND o.customer.id.c_id=:customerId ORDER BY o.id.o_id DESC LIMIT 1")
    Optional<Oorder> getOrderDetails(@Param("warehouseId") int warehouseId, @Param("districtId") int districtId, @Param("customerId") int customerId);
}