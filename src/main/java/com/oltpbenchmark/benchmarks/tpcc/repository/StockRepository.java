/**
 * BSD 3-Clause License
 * Copyright (c) 2024, Anonymous Peer Review
 */

package com.oltpbenchmark.benchmarks.tpcc.repository;

import com.oltpbenchmark.benchmarks.tpcc.model.entities.Stock;
import com.oltpbenchmark.benchmarks.tpcc.model.entities.primarykeys.StockPK;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface StockRepository extends JpaRepository<Stock, StockPK> {

    @Query("SELECT s FROM Stock s WHERE s.id=:stockId")
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Stock> findByIdForUpdate(@Param("stockId") StockPK stockId);
}
