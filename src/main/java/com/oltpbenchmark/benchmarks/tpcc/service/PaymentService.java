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
import com.oltpbenchmark.benchmarks.tpcc.model.entities.District;
import com.oltpbenchmark.benchmarks.tpcc.model.entities.History;
import com.oltpbenchmark.benchmarks.tpcc.model.entities.Warehouse;
import com.oltpbenchmark.benchmarks.tpcc.model.entities.primarykeys.CustomerPK;
import com.oltpbenchmark.benchmarks.tpcc.model.entities.primarykeys.DistrictPK;
import com.oltpbenchmark.benchmarks.tpcc.model.dtos.payment.PaymentRequestModel;
import com.oltpbenchmark.benchmarks.tpcc.model.dtos.payment.PaymentResponseModel;
import com.oltpbenchmark.benchmarks.tpcc.repository.CustomerRepository;
import com.oltpbenchmark.benchmarks.tpcc.repository.DistrictRepository;
import com.oltpbenchmark.benchmarks.tpcc.repository.HistoryRepository;
import com.oltpbenchmark.benchmarks.tpcc.repository.WarehouseRepository;
import com.oltpbenchmark.exceptions.UnexpectedResultException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;

@Service
public class PaymentService {

    private final WarehouseRepository warehouseRepository;

    private final DistrictRepository districtRepository;

    private final CustomerRepository customerRepository;

    private final HistoryRepository historyRepository;

    public PaymentService(
        WarehouseRepository warehouseRepository,
        DistrictRepository districtRepository,
        CustomerRepository customerRepository,
        HistoryRepository historyRepository
    ) {
        this.warehouseRepository = warehouseRepository;
        this.districtRepository = districtRepository;
        this.customerRepository = customerRepository;
        this.historyRepository = historyRepository;
    }

    @Transactional
    public PaymentResponseModel paymentTransactionUsingCustomerId(Integer terminalWarehouseId, Integer terminalDistrictId, Integer customerId, PaymentRequestModel requestPayload) {
        return this.paymentTransaction(terminalWarehouseId, terminalDistrictId, customerId, null, requestPayload);
    }

    @Transactional
    public PaymentResponseModel paymentTransactionUsingCustomerLastName(Integer terminalWarehouseId, Integer terminalDistrictId, String customerLastName, PaymentRequestModel requestPayload) {
        return this.paymentTransaction(terminalWarehouseId, terminalDistrictId, null, customerLastName, requestPayload);
    }

    @Transactional
    PaymentResponseModel paymentTransaction(Integer terminalWarehouseId, Integer terminalDistrictId, Integer customerId, String customerLastName, PaymentRequestModel requestPayload) {
        BigDecimal paymentAmount = requestPayload.getH_amount();
        Warehouse terminalWarehouse = this.getWarehouse(terminalWarehouseId);
        this.updateWarehouse(terminalWarehouse, paymentAmount);

        District terminalDistrict = this.getDistrict(terminalWarehouse, terminalDistrictId);
        this.updateDistrict(terminalDistrict, paymentAmount);

        Customer customer = customerId == null ?
            this.getCustomerUsingLastName(requestPayload.getC_w_id(), requestPayload.getC_d_id(), customerLastName) :
            this.getCustomerById(requestPayload.getC_w_id(), requestPayload.getC_d_id(), customerId);

        if (customer.getC_credit().equals("BC"))
            this.updateCustomerBalanceAndData(terminalDistrict, customer, paymentAmount);
        else
            this.updateCustomerBalance(customer, paymentAmount);

        Timestamp paymentDate = this.insertHistory(customer, terminalDistrict, paymentAmount);

        return this.buildPaymentResponse(terminalWarehouse, terminalDistrict, customer, paymentAmount, paymentDate);
    }

    @Transactional
    PaymentResponseModel buildPaymentResponse(Warehouse terminalWarehouse, District terminalDistrict, Customer customer, BigDecimal paymentAmount, Timestamp paymentDate) {
        PaymentResponseModel response = new PaymentResponseModel();
        response.setW_id(terminalWarehouse.getId());
        if (terminalDistrict.getId() != null){
            response.setD_id(terminalDistrict.getId().getD_id());
        }
        else {
            throw new UnexpectedResultException("The primary key of the terminal district is null");
        }

        if (customer.getId() != null){
            response.setC_id(customer.getId().getC_id());
            if (customer.getId().getDistrictPK() != null){
                response.setC_w_id(customer.getId().getDistrictPK().getD_w_id());
                response.setC_d_id(customer.getId().getDistrictPK().getD_id());
            }
            else {
                throw new UnexpectedResultException("The district primary key associated to the customer's primary key is null");
            }
        }
        else {
            throw new UnexpectedResultException("The customer's primary key is null");
        }
        response.setH_amount(paymentAmount);
        response.setH_date(paymentDate);
        // Terminal warehouse:
        response.setW_street_1(terminalWarehouse.getW_street_1());
        response.setW_street_2(terminalWarehouse.getW_street_2());
        response.setW_city(terminalWarehouse.getW_city());
        response.setW_state(terminalWarehouse.getW_state());
        response.setW_zip(terminalWarehouse.getW_zip());
        // Terminal district:
        response.setD_street_1(terminalDistrict.getD_street_1());
        response.setD_street_2(terminalDistrict.getD_street_2());
        response.setD_city(terminalDistrict.getD_city());
        response.setD_state(terminalDistrict.getD_state());
        response.setD_zip(terminalDistrict.getD_zip());
        // Customer data:
        response.setC_first(customer.getC_first());
        response.setC_middle(customer.getC_middle());
        response.setC_last(customer.getC_last());
        response.setC_street_1(customer.getC_street_1());
        response.setC_street_2(customer.getC_street_2());
        response.setC_city(customer.getC_city());
        response.setC_state(customer.getC_state());
        response.setC_zip(customer.getC_zip());
        response.setC_phone(customer.getC_phone());
        response.setC_since(customer.getC_since());
        response.setC_credit(customer.getC_credit());
        response.setC_credit_lim(customer.getC_credit_lim());
        response.setC_discount(customer.getC_discount());
        response.setC_balance(customer.getC_balance());

        String customerData = customer.getC_data();
        // See TPC-C: 2.5.3.3:
        if (customer.getC_credit().equals("BC") && customerData != null) {
            if (customerData.length() > 200) {
                response.setC_data(customerData.substring(0, 200));
            } else {
                response.setC_data(customerData);
            }
        }
        else {
            response.setC_data(null);
        }
        return response;
    }

    @Transactional
    Warehouse getWarehouse(Integer terminalWarehouse) {
        return this.warehouseRepository.findById(terminalWarehouse)
            .orElseThrow(() -> new UnexpectedResultException("W_ID=" + terminalWarehouse + " not found!"));
    }

    @Transactional
    void updateWarehouse(Warehouse terminalWarehouse, BigDecimal paymentAmount) {
        // The update will be fired when the transaction will be committed.
        terminalWarehouse.setW_ytd(terminalWarehouse.getW_ytd().add(paymentAmount));
    }

    @Transactional
    District getDistrict(Warehouse terminalWarehouse, Integer terminalDistrictId) {
        return this.districtRepository.findById(new DistrictPK(terminalDistrictId, terminalWarehouse.getId()))
            .orElseThrow(() -> new UnexpectedResultException("D_ID=" + terminalDistrictId + " D_W_ID=" + terminalWarehouse.getId() + " not found!"));
    }

    @Transactional
    void updateDistrict(District terminalDistrict, BigDecimal paymentAmount) {
        // The update will be fired when the transaction will be committed.
        terminalDistrict.setD_ytd(terminalDistrict.getD_ytd().add(paymentAmount));
    }

    @Transactional
    Customer getCustomerById(Integer customerWarehouseId, Integer customerDistrictId, Integer customerId) {
        return this.customerRepository.findById(new CustomerPK(customerId, new DistrictPK(customerDistrictId, customerWarehouseId)))
            .orElseThrow(() -> new UnexpectedResultException("C_ID=" + customerId + " C_D_ID=" + customerDistrictId + " C_W_ID=" + customerWarehouseId + " not found!"));
    }

    @Transactional
    Customer getCustomerUsingLastName(Integer customerWarehouseId, Integer customerDistrictId, String customerLastName) {
        List<Customer> customers = this.customerRepository.getAllCustomersByLastNameBasedOnDistrictIdAndWarehouseId(customerLastName, customerDistrictId, customerWarehouseId);

        if (customers.isEmpty()) {
            throw new UnexpectedResultException(String.format("Failed to get CUSTOMER [C_W_ID=%d, C_D_ID=%d, C_LAST=%s]", customerWarehouseId, customerDistrictId, customerLastName));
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
    String getCustomerData(District terminalDistrict, Customer customer, BigDecimal paymentAmount) throws UnexpectedResultException {
        DistrictPK terminalDistrictPK = terminalDistrict.getId();
        if(customer.getId() != null){
            DistrictPK customerDistrictPK = customer.getId().getDistrictPK();
            if(customerDistrictPK != null && terminalDistrictPK != null){
                String c_data = customer.getId().getC_id() + " " + customerDistrictPK.getD_id() + " " + customerDistrictPK.getD_w_id() + " "
                    + terminalDistrictPK.getD_id() + " " + terminalDistrictPK.getD_w_id() + " " + paymentAmount + " | "
                    + customer.getC_data();
                if (c_data.length() > 500) {
                    c_data = c_data.substring(0, 500);
                }
                return c_data;
            }
            else {
                throw new UnexpectedResultException("The terminal or/and the customer's district primary key(s) is/are null");
            }
        }
        else {
            throw new UnexpectedResultException("The customer's primary key is null");
        }
    }

    @Transactional
    void updateCustomerBalance(Customer customer, BigDecimal paymentAmount) {
        // The update will be fired when the transaction will be committed.
        customer.setC_balance(customer.getC_balance().subtract(paymentAmount));
        customer.setC_ytd_payment(customer.getC_ytd_payment().add(paymentAmount));
        customer.setC_payment_cnt(customer.getC_payment_cnt() + 1);
    }

    @Transactional
    void updateCustomerBalanceAndData(District terminalDistrict, Customer customer, BigDecimal paymentAmount) {
        // The update will be fired when the transaction will be committed.
        this.updateCustomerBalance(customer, paymentAmount);
        customer.setC_data(this.getCustomerData(terminalDistrict, customer, paymentAmount));
    }

    @Transactional
    Timestamp insertHistory(Customer customer, District terminalDistrict, BigDecimal paymentAmount) throws UnexpectedResultException {
        if(terminalDistrict.getWarehouse() != null){
            String w_name = terminalDistrict.getWarehouse().getW_name();
            String d_name = terminalDistrict.getD_name();
            if (w_name.length() > 10) {
                w_name = w_name.substring(0, 10);
            }
            if (d_name.length() > 10) {
                d_name = d_name.substring(0, 10);
            }
            String h_data = w_name + "    " + d_name;

            Timestamp paymentDate = new Timestamp(System.currentTimeMillis());
            History newHistory = new History(customer, paymentDate, h_data);
            newHistory.setDistrict(terminalDistrict);
            newHistory.setH_amount(paymentAmount);
            this.historyRepository.save(newHistory);
            return paymentDate;
        }
        else {
            throw new UnexpectedResultException("The warehouse associated to the district terminal is null");
        }
    }
}
