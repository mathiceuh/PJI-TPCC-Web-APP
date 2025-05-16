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

import com.oltpbenchmark.benchmarks.tpcc.model.entities.*;
import com.oltpbenchmark.benchmarks.tpcc.model.entities.primarykeys.CustomerPK;
import com.oltpbenchmark.benchmarks.tpcc.model.entities.primarykeys.DistrictPK;
import com.oltpbenchmark.benchmarks.tpcc.model.entities.primarykeys.StockPK;
import com.oltpbenchmark.benchmarks.tpcc.model.dtos.newOrder.response.success.AdditionalDataForNewOrderResponse;
import com.oltpbenchmark.benchmarks.tpcc.model.dtos.newOrder.NewOrderResponseBaseModel;
import com.oltpbenchmark.benchmarks.tpcc.model.dtos.newOrder.response.success.OrderLineModelForNewOrderResponse;
import com.oltpbenchmark.benchmarks.tpcc.model.dtos.newOrder.NewOrderResponseBuilder;
import com.oltpbenchmark.benchmarks.tpcc.model.dtos.newOrder.request.NewOrderRequestModel;
import com.oltpbenchmark.benchmarks.tpcc.repository.*;
import com.oltpbenchmark.exceptions.UnexpectedResultException;
import com.oltpbenchmark.exceptions.UnprocessableNewOrderException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

@Service
public class NewOrderService {

    private final WarehouseRepository warehouseRepository;

    private final DistrictRepository districtRepository;

    private final CustomerRepository customerRepository;

    private final OorderRepository oorderRepository;

    private final NewOrderRepository newOrderRepository;

    private final ItemRepository itemRepository;

    private final StockRepository stockRepository;

    private final OrderLineRepository orderLineRepository;

    public NewOrderService(
        WarehouseRepository warehouseRepository,
        DistrictRepository districtRepository,
        CustomerRepository customerRepository,
        OorderRepository oorderRepository,
        NewOrderRepository newOrderRepository,
        ItemRepository itemRepository,
        StockRepository stockRepository,
        OrderLineRepository orderLineRepository
    ) {
        this.warehouseRepository = warehouseRepository;
        this.districtRepository = districtRepository;
        this.customerRepository = customerRepository;
        this.oorderRepository = oorderRepository;
        this.newOrderRepository = newOrderRepository;
        this.itemRepository = itemRepository;
        this.stockRepository = stockRepository;
        this.orderLineRepository = orderLineRepository;
    }

    @Transactional
    public NewOrderResponseBuilder newOrderTransaction(Integer terminalWarehouseId, Integer terminalDistrictId, NewOrderRequestModel requestPayload) throws UnprocessableNewOrderException, UnexpectedResultException {
        Warehouse warehouse = this.getWarehouse(terminalWarehouseId);
        District district = this.getDistrict(terminalWarehouseId, terminalDistrictId);
        Integer orderId = district.getD_next_o_id();
        this.incrementAndFlushDistrictNextOrderId(district,orderId);

        Customer customer = this.getCustomer(requestPayload.getC_id(), district.getId());

        List<NewOrderRequestModel.OrderLineModel> orderLinesToProceed = requestPayload.getOrder_lines();
        int orderLineCount = orderLinesToProceed.size(); // TPC-C o_ol_cnt

        // If the order includes only home order-lines, then
        // O_ALL_LOCAL is set to 1, otherwise O_ALL_LOCAL is set to 0:
        boolean allItemsAreLocal = orderLinesToProceed.stream().allMatch(orderLine -> orderLine.getOl_supply_w_id().equals(warehouse.getId()));

        // The `orderId` variable is used to avoid a shift in orders numbering as the district D_NEXT_O_ID
        // was updated to release the pessimistic lock.
        Oorder oorder = this.insertOpenOrder(orderId,customer, orderLineCount, allItemsAreLocal ? 1 : 0);
        this.insertNewOrder(oorder);

        BigDecimal sumOfOrderLinesAmount = BigDecimal.ZERO;
        List<OrderLineModelForNewOrderResponse> orderLineResponses = new ArrayList<>();
        for (int ol_number = 1; ol_number <= orderLineCount; ol_number++) {
            NewOrderRequestModel.OrderLineModel orderLineModel = orderLinesToProceed.get(ol_number - 1);
            Integer ol_item_id = orderLineModel.getOl_i_id();
            Integer ol_supply_w = orderLineModel.getOl_supply_w_id();
            Integer ol_quantity = orderLineModel.getOl_quantity();

            // this may occasionally error and that's ok!
            Item item = this.getItemOrElseThrowsUserAbortException(ol_item_id, oorder);

            BigDecimal ol_amount = item.getI_price().multiply(BigDecimal.valueOf(ol_quantity));

            Stock stock = this.getStock(ol_supply_w, item.getId());

            int s_remote_cnt_increment = ol_supply_w.equals(warehouse.getId()) ? 0 : 1;

            String ol_dist_info = this.getDistInfo(terminalDistrictId, stock);
            this.insertOrderLine(oorder, stock , ol_number, ol_quantity, ol_amount, ol_dist_info);
            this.updateStock(stock, ol_quantity,s_remote_cnt_increment);

            OrderLineModelForNewOrderResponse orderLineResponse = new OrderLineModelForNewOrderResponse();
            orderLineResponse.setOl_supply_w_id(ol_supply_w);
            orderLineResponse.setOl_i_id(ol_item_id);
            orderLineResponse.setI_name(item.getI_name());
            orderLineResponse.setOl_quantity(ol_quantity);
            orderLineResponse.setS_quantity(stock.getS_quantity());
            orderLineResponse.setBrand_generic(item.getI_data().contains("ORIGINAL")
                && stock.getS_data().contains("ORIGINAL") ? "B" : "G"); // See TPC-C: 2.4.2.2
            orderLineResponse.setI_price(item.getI_price());
            orderLineResponse.setOl_amount(ol_amount);
            sumOfOrderLinesAmount = sumOfOrderLinesAmount.add(ol_amount);
            orderLineResponses.add(orderLineResponse);
        }

        BigDecimal orderTotalAmount = sumOfOrderLinesAmount.multiply(BigDecimal.valueOf(1 - customer.getC_discount())).multiply(BigDecimal.valueOf(1 + warehouse.getW_tax() + district.getD_tax())); // See TPC-C total_amount

        // See TPC-C: 2.4.3.3
        NewOrderResponseBaseModel responseBaseModel = new NewOrderResponseBaseModel();

        responseBaseModel.setW_id(terminalWarehouseId);
        responseBaseModel.setD_id(terminalDistrictId);

        if(customer.getId() != null){
            responseBaseModel.setC_id(customer.getId().getC_id());
        }
        else {
            throw new UnexpectedResultException("The customer's primary key is null");
        }

        responseBaseModel.setC_last(customer.getC_last());
        responseBaseModel.setC_credit(customer.getC_credit());
        if(oorder.getId() != null){
            responseBaseModel.setO_id(oorder.getId().getO_id());
        }
        else {
            throw new UnexpectedResultException("The order's primary key is null");
        }

        AdditionalDataForNewOrderResponse responseAdditionalData = new AdditionalDataForNewOrderResponse();
        responseAdditionalData.setW_tax(warehouse.getW_tax());
        responseAdditionalData.setD_tax(district.getD_tax());
        responseAdditionalData.setO_entry_date(oorder.getO_entry_d());
        responseAdditionalData.setO_ol_cnt(oorder.getO_ol_cnt());
        responseAdditionalData.setTotal_amount(orderTotalAmount);
        responseAdditionalData.setC_discount(customer.getC_discount());
        responseAdditionalData.setOrder_lines(orderLineResponses);

        return new NewOrderResponseBuilder()
            .setBaseResponseModel(responseBaseModel)
            .setAdditionalData(responseAdditionalData)
            .setMessage(null);
    }

    @Transactional
    void incrementAndFlushDistrictNextOrderId(District district, Integer currentOrderId) {
        if (district != null){
            district.setD_next_o_id(currentOrderId + 1);
            // Explicit flush to release the pessimistic lock set on the #getDistrict method.
            // Otherwise, the update will be fired when the transaction will be committed.
            this.districtRepository.flush();
        }
        else {
            throw new UnexpectedResultException("The district associated to the customer is null");
        }
    }

    @Transactional
    Warehouse getWarehouse(Integer w_id) throws UnexpectedResultException {
        return this.warehouseRepository.findById(w_id)
            .orElseThrow(() -> new UnexpectedResultException("W_ID=" + w_id + " not found!"));
    }

    @Transactional
    District getDistrict(Integer w_id, Integer d_id) throws UnexpectedResultException {
        return this.districtRepository.findByIdForUpdate(new DistrictPK(d_id, w_id))
            .orElseThrow(() -> new UnexpectedResultException("D_ID=" + d_id + " D_W_ID=" + w_id + " not found!"));
    }

    @Transactional
    Customer getCustomer(Integer customerId, DistrictPK districtPK) throws UnexpectedResultException {
        return this.customerRepository.findById(new CustomerPK(customerId, districtPK))
            .orElseThrow(() -> new UnexpectedResultException("C_ID=" + customerId + " C_D_ID=" + districtPK.getD_id() + " C_W_ID=" + districtPK.getD_w_id() + " not found!"));
    }

    @Transactional
    Oorder insertOpenOrder(Integer o_id, Customer customer, Integer o_ol_cnt, Integer o_all_local) {
        if(customer.getDistrict() != null ){
            Oorder newOrder = new Oorder(o_id, customer);
            newOrder.setO_carrier_id(null); // TPC-C std 2.4.2.2
            newOrder.setO_all_local(o_all_local);
            newOrder.setO_ol_cnt(o_ol_cnt);
            newOrder.setO_entry_d(new Timestamp(System.currentTimeMillis()));
            this.oorderRepository.save(newOrder);
            return newOrder;
        }
        else {
            throw new UnexpectedResultException("The customer's district is null");
        }
    }

    @Transactional
    void insertNewOrder(Oorder order) {
        com.oltpbenchmark.benchmarks.tpcc.model.entities.NewOrder newOrder = new com.oltpbenchmark.benchmarks.tpcc.model.entities.NewOrder(order);
        this.newOrderRepository.save(newOrder);
    }

    @Transactional //On UnprocessableNewOrderException exception the transaction will roll back
    Item getItemOrElseThrowsUserAbortException(Integer ol_i_id, Oorder order) throws UnprocessableNewOrderException, UnexpectedResultException {
        // This is (hopefully) an expected error: this is an expected new order rollback
        return this.itemRepository.findById(ol_i_id)
            .orElseThrow(() -> {
                NewOrderResponseBaseModel responseBaseModel = new NewOrderResponseBaseModel();
                // See TPC-C : 2.4.3.4
                Customer customer = order.getCustomer();
                if(customer != null && customer.getId() != null && customer.getId().getDistrictPK() != null){
                    responseBaseModel.setW_id(customer.getId().getDistrictPK().getD_w_id());
                    responseBaseModel.setD_id(customer.getId().getDistrictPK().getD_id());
                }
                else {
                    throw new UnexpectedResultException("The customer, the customer's primary key or the primary key of the associated district is null");
                }
                responseBaseModel.setC_id(customer.getId().getC_id());
                responseBaseModel.setC_last(customer.getC_last());
                responseBaseModel.setC_credit(customer.getC_credit());
                if(order.getId() != null){
                    responseBaseModel.setO_id(order.getId().getO_id());
                }
                else {
                    throw new UnexpectedResultException("The order's primary key is null");
                }
                return new UnprocessableNewOrderException(
                    new NewOrderResponseBuilder()
                        .setBaseResponseModel(responseBaseModel)
                        .setAdditionalData(null)
                        .setMessage("Item number is not valid")
                );
            });
    }

    @Transactional
    Stock getStock(Integer ol_supply_w_id, Integer itemId) throws UnexpectedResultException {
        return this.stockRepository.findByIdForUpdate(new StockPK(itemId, ol_supply_w_id))
            .orElseThrow(() -> new UnexpectedResultException("S_I_ID=" + itemId + " and " + "S_W_ID=" + ol_supply_w_id +" not found!"));
    }

    @Transactional
    void updateStock(Stock stock, Integer ol_quantity, Integer s_remote_cnt_increment){
        int s_quantity = stock.getS_quantity();
        if (s_quantity - ol_quantity >= 10)
            s_quantity -= ol_quantity;
        else
            s_quantity += -ol_quantity + 91;
        stock.setS_quantity(s_quantity);
        stock.setS_ytd(stock.getS_ytd().add(BigDecimal.valueOf(ol_quantity)));
        stock.setS_order_cnt(stock.getS_order_cnt() + 1);
        stock.setS_remote_cnt(stock.getS_remote_cnt() + s_remote_cnt_increment);
    }

    @Transactional
    String getDistInfo(Integer d_id, Stock s) {
        return switch (d_id) {
            case 1 -> s.getS_dist_01();
            case 2 -> s.getS_dist_02();
            case 3 -> s.getS_dist_03();
            case 4 -> s.getS_dist_04();
            case 5 -> s.getS_dist_05();
            case 6 -> s.getS_dist_06();
            case 7 -> s.getS_dist_07();
            case 8 -> s.getS_dist_08();
            case 9 -> s.getS_dist_09();
            case 10 -> s.getS_dist_10();
            default -> null;
        };
    }

    @Transactional
    void insertOrderLine(Oorder oorder, Stock stock, Integer ol_number, Integer ol_quantity, BigDecimal ol_amount, String ol_dist_info) {
        OrderLine newOrderLine = new OrderLine(oorder, ol_number);
        newOrderLine.setStock(stock);
        newOrderLine.setOl_quantity(ol_quantity);
        newOrderLine.setOl_amount(ol_amount);
        newOrderLine.setOl_dist_info(ol_dist_info);
        newOrderLine.setOl_delivery_d(null); // See TPC-C: explicitly defined
        this.orderLineRepository.save(newOrderLine);
    }
}
