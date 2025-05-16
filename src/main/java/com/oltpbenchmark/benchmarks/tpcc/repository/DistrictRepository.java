/**
 * BSD 3-Clause License
 * Copyright (c) 2024, Anonymous Peer Review
 */

package com.oltpbenchmark.benchmarks.tpcc.repository;

import com.oltpbenchmark.benchmarks.tpcc.model.entities.District;
import com.oltpbenchmark.benchmarks.tpcc.model.entities.primarykeys.DistrictPK;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface DistrictRepository extends JpaRepository<District, DistrictPK> {

    @Query("SELECT d FROM District d WHERE d.id=:districtId")
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<District> findByIdForUpdate(@Param("districtId") DistrictPK districtId);
}
