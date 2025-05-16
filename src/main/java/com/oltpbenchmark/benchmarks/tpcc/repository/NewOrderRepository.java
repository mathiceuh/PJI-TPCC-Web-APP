/**
 * BSD 3-Clause License
 * Copyright (c) 2024, Anonymous Peer Review
 */

package com.oltpbenchmark.benchmarks.tpcc.repository;

import com.oltpbenchmark.benchmarks.tpcc.model.entities.NewOrder;
import com.oltpbenchmark.benchmarks.tpcc.model.entities.primarykeys.OorderPK;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface NewOrderRepository extends JpaRepository<NewOrder, OorderPK> {

    @Query("SELECT no FROM NewOrder no WHERE no.id.o_d_id=:districtId AND no.id.o_w_id=:warehouseId ORDER BY no.id.o_id ASC LIMIT 1")
    Optional<NewOrder> findOneByDistrictIdAndWarehouseId(@Param("districtId") int districtId, @Param("warehouseId") int warehouseId);
}