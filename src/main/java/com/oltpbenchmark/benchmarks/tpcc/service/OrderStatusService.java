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
import com.oltpbenchmark.benchmarks.tpcc.model.entities.Oorder;
import com.oltpbenchmark.benchmarks.tpcc.model.entities.primarykeys.CustomerPK;
import com.oltpbenchmark.benchmarks.tpcc.model.entities.primarykeys.DistrictPK;
import com.oltpbenchmark.benchmarks.tpcc.model.dtos.orderStatus.OrderStatusResponseModel;
import com.oltpbenchmark.benchmarks.tpcc.repository.CustomerRepository;
import com.oltpbenchmark.benchmarks.tpcc.repository.OorderRepository;
import com.oltpbenchmark.exceptions.UnexpectedResultException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

@Service
public class OrderStatusService {

    private final CustomerRepository customerRepository;

    private final OorderRepository oorderRepository;

    public OrderStatusService(CustomerRepository customerRepository, OorderRepository oorderRepository) {
        this.customerRepository = customerRepository;
        this.oorderRepository = oorderRepository;
    }

    @Transactional
    public OrderStatusResponseModel OrderStatusTransactionUsingCustomerId(Integer warehouseId, Integer districtId, Integer customerId) {
        return this.orderStatusTransaction(this.getCustomerById(warehouseId, districtId, customerId));
    }

    @Transactional
    public OrderStatusResponseModel OrderStatusTransactionUsingCustomerLastName(Integer warehouseId, Integer districtId, String customerLastName) {
        return this.orderStatusTransaction(this.getCustomerUsingLastName(warehouseId, districtId, customerLastName));
    }

    @Transactional
    Customer getCustomerById(Integer warehouseId, Integer districtId, Integer customerId) {
        return this.customerRepository.findById(new CustomerPK(customerId, new DistrictPK(districtId, warehouseId))).orElseThrow(() -> new UnexpectedResultException("C_ID=" + customerId + " C_D_ID=" + districtId + " C_W_ID=" + warehouseId + " not found!"));
    }

    @Transactional
    Customer getCustomerUsingLastName(Integer warehouseId, Integer districtId, String customerLastName) {
        List<Customer> customers = this.customerRepository.getAllCustomersByLastNameBasedOnDistrictIdAndWarehouseId(customerLastName, districtId, warehouseId);

        if (customers.isEmpty()) {
            throw new UnexpectedResultException(String.format("Failed to get CUSTOMER [C_W_ID=%d, C_D_ID=%d, C_LAST=%s]", warehouseId, districtId, customerLastName));
        }

        // TPC-C 2.5.2.2: Position n / 2 rounded up to the next integer, but that counts starting from 1.
        // index will contain the index of the middle element (or the left-middle element in the case of an even-sized list)
        int index = customers.size() / 2;
        if (customers.size() % 2 == 0) {
            index -= 1;
        }
        return customers.get(index);
    }

    @Transactional
    OrderStatusResponseModel orderStatusTransaction(Customer customer) throws UnexpectedResultException {
        CustomerPK customerPK = customer.getId();
        if(customerPK != null){
            Oorder order = this.getMostRecentOrder(customerPK);
            OrderStatusResponseModel response = new OrderStatusResponseModel();

            DistrictPK districtPK = customerPK.getDistrictPK();
            if(districtPK != null){
                response.setW_id(districtPK.getD_w_id());
                response.setD_id(districtPK.getD_id());
                response.setC_id(customerPK.getC_id());
                response.setC_first(customer.getC_first());
                response.setC_middle(customer.getC_middle());
                response.setC_last(customer.getC_last());
                response.setC_balance(customer.getC_balance());

                if(order.getId() != null){
                    response.setO_id(order.getId().getO_id());
                }
                else {
                    throw new UnexpectedResultException("The order's identifier is null");
                }

                response.setO_entry_d(order.getO_entry_d());
                response.setO_carrier_id(order.getO_carrier_id());
                response.setOrder_lines(this.getOrderLines(order));
                return response;
            }
            else {
                throw new UnexpectedResultException("The district's primary key is null");
            }
        }
        else {
            throw new UnexpectedResultException("The customer's primary key is null");
        }
    }

    @Transactional
    Oorder getMostRecentOrder(CustomerPK customerPK) throws UnexpectedResultException {
        Integer d_w_id = customerPK.getDistrictPK().getD_w_id();
        Integer d_id = customerPK.getDistrictPK().getD_id();
        Integer c_id = customerPK.getC_id();
        if(customerPK != null && customerPK.getDistrictPK() != null && d_w_id !=null && d_id !=null && c_id != null){
                return this.oorderRepository.getOrderDetails(d_w_id, d_id, c_id)
                        .orElseThrow(() -> new UnexpectedResultException("d_w_id=" + d_w_id + " d_id=" + d_id + " c_id=" + c_id + " not found!!"));
        }
        else {
            throw new UnexpectedResultException("The customer's primary key is null or one of its related fields is null");
        }
    }

    @Transactional
    List<OrderStatusResponseModel.OrderLineResponseModel> getOrderLines(Oorder order) throws UnexpectedResultException {
        if(order.getOrderLines() != null){
            return order.getOrderLines().stream().map((orderLine) -> {
                OrderStatusResponseModel.OrderLineResponseModel orderLineResponse = new OrderStatusResponseModel.OrderLineResponseModel();
                if(orderLine.getStock() != null && orderLine.getStock().getId() != null){
                    orderLineResponse.setOl_supply_w_id(orderLine.getStock().getId().getS_w_id());
                    orderLineResponse.setOl_i_id(orderLine.getStock().getId().getS_i_id());
                }
                else {
                    throw new UnexpectedResultException("The stock or the stock's primary key is null");
                }
                orderLineResponse.setOl_quantity(orderLine.getOl_quantity());
                orderLineResponse.setOl_amount(orderLine.getOl_amount());
                orderLineResponse.setOl_delivery_d(orderLine.getOl_delivery_d());// 2.6.3.3 null date is represented by Java null
                return orderLineResponse;
            }).toList();
        }
        else {
            return Collections.emptyList();
        }
    }
}
