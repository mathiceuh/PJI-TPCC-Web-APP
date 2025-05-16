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

import com.oltpbenchmark.benchmarks.tpcc.model.entities.Customer;
import com.oltpbenchmark.benchmarks.tpcc.model.entities.NewOrder;
import com.oltpbenchmark.benchmarks.tpcc.model.entities.Oorder;
import com.oltpbenchmark.benchmarks.tpcc.model.entities.OrderLine;
import com.oltpbenchmark.benchmarks.tpcc.model.entities.primarykeys.OorderPK;
import com.oltpbenchmark.benchmarks.tpcc.model.dtos.delivery.DeliveryRequestModel;
import com.oltpbenchmark.benchmarks.tpcc.model.dtos.delivery.DeliveryResponseModel;
import com.oltpbenchmark.benchmarks.tpcc.repository.NewOrderRepository;
import com.oltpbenchmark.benchmarks.tpcc.repository.OrderLineRepository;
import com.oltpbenchmark.exceptions.UnexpectedResultException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.Optional;

@Service
public class DeliveryService {

    private static final String DELIVERY_DEFAULT_SUCCESS_MESSAGE = "Delivery has been queued";

    private final NewOrderRepository newOrderRepository;

    private final OrderLineRepository orderLineRepository;

    public DeliveryService(
        NewOrderRepository newOrderRepository,
        OrderLineRepository orderLineRepository
    ) {
        this.newOrderRepository = newOrderRepository;
        this.orderLineRepository = orderLineRepository;
    }

    @Transactional
    public DeliveryResponseModel deliveryTransaction(DeliveryRequestModel request) throws UnexpectedResultException {
        for (int d_id = 1; d_id <= request.getDistrict_upper_id(); d_id++) {

            Optional<NewOrder> oldestUndeliveredOrder = this.newOrderRepository.findOneByDistrictIdAndWarehouseId(d_id, request.getW_id());

            if (oldestUndeliveredOrder.isEmpty()) {
                // Any order to deliver for the current district.
                continue;
            }

            this.deleteNewOrder(oldestUndeliveredOrder.get());

            // Retrieves the order associated to the "oldest undelivered new order" one
            Oorder oorder = oldestUndeliveredOrder.get().getOorder();
            if(oorder != null){
                this.updateCarrierId(oorder, request.getO_carrier_id());

                this.updateDeliveryDate(oorder);

                BigDecimal orderLineTotal = this.getOrderLineTotal(oorder);

                this.updateBalanceAndDelivery(orderLineTotal, oorder);
            }
            else {
                throw new UnexpectedResultException("The order is null");
            }
        }
        DeliveryResponseModel response = new DeliveryResponseModel();
        response.setW_id(request.getW_id());
        response.setO_carrier_id(request.getO_carrier_id());
        response.setMessage(DELIVERY_DEFAULT_SUCCESS_MESSAGE);
        return response;
    }

    @Transactional
    void deleteNewOrder(NewOrder oldNewOrder) {
        this.newOrderRepository.delete(oldNewOrder);
    }

    @Transactional
    void updateCarrierId(Oorder order, Integer carrierId) {
        order.setO_carrier_id(carrierId);
    }

    @Transactional
    void updateDeliveryDate(Oorder order) {
        Timestamp timestamp = new Timestamp(System.currentTimeMillis());
        if(order.getOrderLines() != null){
            for (OrderLine ol : order.getOrderLines()) {
                ol.setOl_delivery_d(timestamp);
            }
        }
    }

    @Transactional
    BigDecimal getOrderLineTotal(Oorder oorder) throws UnexpectedResultException {
        OorderPK orderPK = oorder.getId();
        if(orderPK != null){
            Integer o_id = orderPK.getO_id();
            Integer o_d_id = orderPK.getO_d_id();
            Integer o_w_id = orderPK.getO_w_id();
            if(o_id != null && o_d_id != null && o_w_id != null){
                return this.orderLineRepository.getOrderTotalAmount(o_id, o_d_id, o_w_id)
                    .orElseThrow(() -> new UnexpectedResultException("o_id=" + o_id + " o_d_id=" + o_d_id + " o_w_id=" + o_w_id + " not found!!"));
            }
            else {
                throw new UnexpectedResultException("One related fields of the order's primary key is null");
            }
        }
        else {
            throw new UnexpectedResultException("The order's primary key is null");
        }
    }

    @Transactional
    void updateBalanceAndDelivery(BigDecimal orderLineTotal, Oorder order) throws UnexpectedResultException {
        Customer c = order.getCustomer();
        if(c != null){
            c.setC_balance(c.getC_balance().add(orderLineTotal));
            c.setC_delivery_cnt(c.getC_delivery_cnt() + 1);
        }
        else {
            throw new UnexpectedResultException("The customer is null");
        }
    }
}
