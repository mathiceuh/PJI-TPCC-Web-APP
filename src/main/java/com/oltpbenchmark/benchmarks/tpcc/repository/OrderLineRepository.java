/**
 * BSD 3-Clause License
 * Copyright (c) 2024, Anonymous Peer Review
 */

package com.oltpbenchmark.benchmarks.tpcc.repository;

import com.oltpbenchmark.benchmarks.tpcc.model.entities.OrderLine;
import com.oltpbenchmark.benchmarks.tpcc.model.entities.primarykeys.OrderLinePK;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Optional;

public interface OrderLineRepository extends JpaRepository<OrderLine, OrderLinePK> {

    @Query(name ="OrderLine.stocklevel.getStockCountJPQL")
    Optional<Long> getStockCount(@Param("orderLineWarehouseId") int orderLineWarehouseId, @Param("orderLineDistrictId") int orderLineDistrictId, @Param("orderLineOorderIdTop") int orderLineOorderIdTop, @Param("orderLineOorderIdBottom") int orderLineOorderIdBottom, @Param("threshold") int threshold);

    @Query(name = "OrderLine.delivery.getOrderLineTotalJPQL" )
    Optional<BigDecimal> getOrderTotalAmount(@Param("orderLineOorderId") int orderLineOorderId, @Param("orderLineDistrictId") int orderLineDistrictId, @Param("orderLineWarehouseId") int orderLineWarehouseId);
}