/**
 * BSD 3-Clause License
 * Copyright (c) 2024, Anonymous Peer Review
 */

package com.oltpbenchmark.benchmarks.tpcc.repository;

import com.oltpbenchmark.benchmarks.tpcc.model.entities.Item;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemRepository extends JpaRepository<Item, Integer> {
}
