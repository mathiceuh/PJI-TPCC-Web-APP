/**
 * BSD 3-Clause License
 * Copyright (c) 2024, Anonymous Peer Review
 */

package com.oltpbenchmark.benchmarks.tpcc.controller;

import com.oltpbenchmark.benchmarks.tpcc.model.dtos.orderStatus.OrderStatusResponseModel;
import com.oltpbenchmark.benchmarks.tpcc.service.OrderStatusService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
public class OrderStatusController {

    private final OrderStatusService orderStatusService;

    public OrderStatusController(OrderStatusService orderStatusService) {
        this.orderStatusService = orderStatusService;
    }

    /**
     * TPC-C order-status transaction endpoint using customer id.
     *
     * @param warehouseId The id of the warehouse associated to the current "TPC-C terminal"
     * i.e. the terminal where the order status should be checked.
     * @param districtId The id of the district associated to the current "TPC-C terminal"
     *  i.e. the terminal where the order status should be checked.
     * @param customerId The customer's id.
     * @return The server response.
     */
    @GetMapping(
        value = "/warehouses/{w_id}/districts/{d_id}/customers/{c_id}/orders",
        consumes = MediaType.ALL_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<OrderStatusResponseModel> proceedOrderStatusUsingCustomerId(
        @PathVariable(name = "w_id")
        @Min(value = 1)
        Integer warehouseId,
        @PathVariable(name = "d_id")
        @Min(value = 1)
        @Max(value = 10)
        Integer districtId,
        @PathVariable(name = "c_id")
        @Min(value = 0)
        Integer customerId
    ) {
        return ResponseEntity.ok(this.orderStatusService.OrderStatusTransactionUsingCustomerId(warehouseId, districtId, customerId));
    }

    /**
     * TPC-C order-status transaction endpoint using customer last name.
     *
     * @param warehouseId The id of the warehouse associated to the current "TPC-C terminal"
     * i.e. the terminal where the order status should be checked.
     * @param districtId  The id of the district associated to the current "TPC-C terminal"
     * i.e. the terminal where the order status should be checked.
     * @param customerLastName The customer's last name.
     * @return The server response.
     */
    @GetMapping(value = "/warehouses/{w_id}/districts/{d_id}/orders",
        consumes = MediaType.ALL_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<OrderStatusResponseModel> proceedOrderStatusUsingCustomerLastName(
        @PathVariable(name = "w_id")
        @Min(value = 1)
        Integer warehouseId,
        @PathVariable(name = "d_id")
        @Min(value = 1)
        @Max(value = 10)
        Integer districtId,
        @RequestParam(name = "c_last") @NotBlank String customerLastName
    ) {
        return ResponseEntity.ok(this.orderStatusService.OrderStatusTransactionUsingCustomerLastName(warehouseId, districtId, customerLastName));
    }
}
