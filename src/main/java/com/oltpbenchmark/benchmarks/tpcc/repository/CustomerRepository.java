/**
 * BSD 3-Clause License
 * Copyright (c) 2024, Anonymous Peer Review
 */

package com.oltpbenchmark.benchmarks.tpcc.repository;

import com.oltpbenchmark.benchmarks.tpcc.model.entities.Customer;
import com.oltpbenchmark.benchmarks.tpcc.model.entities.primarykeys.CustomerPK;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CustomerRepository extends JpaRepository<Customer, CustomerPK> {

    @Query("SELECT c FROM Customer c WHERE c.id.districtPK.d_w_id=:warehouseId AND c.id.districtPK.d_id=:districtId AND c.c_last=:customerLastName ORDER BY c.c_first")
    List<Customer> getAllCustomersByLastNameBasedOnDistrictIdAndWarehouseId(@Param("customerLastName") String customerLastName, @Param("districtId") int districtId, @Param("warehouseId") int warehouseId);
}
