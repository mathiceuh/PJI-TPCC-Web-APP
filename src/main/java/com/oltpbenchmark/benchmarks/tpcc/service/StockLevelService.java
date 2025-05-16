/*
 * Copyright 2020 by OLTPBenchmark Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */
// Modified and licensed under BSD 3-Clause License
// Copyright (c) 2024, Anonymous Peer Review All rights reserved.

package com.oltpbenchmark.benchmarks.tpcc.service;

import com.oltpbenchmark.benchmarks.tpcc.model.entities.primarykeys.DistrictPK;
import com.oltpbenchmark.benchmarks.tpcc.model.dtos.stocklevel.StockLevelResponseModel;
import com.oltpbenchmark.benchmarks.tpcc.repository.DistrictRepository;
import com.oltpbenchmark.benchmarks.tpcc.repository.OrderLineRepository;
import com.oltpbenchmark.exceptions.UnexpectedResultException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StockLevelService {

    private final DistrictRepository districtRepository;

    private final OrderLineRepository orderLineRepository;

    public StockLevelService(DistrictRepository districtRepository, OrderLineRepository orderLineRepository) {
        this.districtRepository = districtRepository;
        this.orderLineRepository = orderLineRepository;
    }

    @Transactional
    public StockLevelResponseModel stockLevelTransaction(Integer warehouseId, Integer districtId, Integer threshold) {
        Integer o_id = this.getOrderId(warehouseId, districtId);
        Long low_stock = this.getStockCount(warehouseId, districtId, threshold, o_id);
        StockLevelResponseModel response = new StockLevelResponseModel();
        response.setW_id(warehouseId);
        response.setD_id(districtId);
        response.setThreshold(threshold);
        response.setLow_stock(low_stock);
        return response;
    }

    @Transactional
    Integer getOrderId(Integer w_id, Integer d_id) {
        return this.districtRepository.findById(new DistrictPK(d_id, w_id)).orElseThrow(() -> new UnexpectedResultException("D_W_ID=" + w_id + " D_ID=" + d_id + " not found!")).getD_next_o_id();
    }

    @Transactional
    Long getStockCount(Integer w_id, Integer d_id, Integer threshold, Integer next_o_id) {
        // TPC-C: Stock count for 20 orders
        return this.orderLineRepository.getStockCount(w_id, d_id, next_o_id, next_o_id - 20, threshold)
                .orElseThrow(() -> new UnexpectedResultException("D_W_ID=" + w_id + " D_ID=" + d_id + " o_id_top=" + next_o_id + " threshold=" + threshold + " not found!"));
    }
}
