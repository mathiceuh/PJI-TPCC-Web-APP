/**
 * BSD 3-Clause License
 * Copyright (c) 2024, Anonymous Peer Review
 */

package com.oltpbenchmark.benchmarks.tpcc.controller;

import com.oltpbenchmark.benchmarks.tpcc.model.dtos.payment.PaymentRequestModel;
import com.oltpbenchmark.benchmarks.tpcc.model.dtos.payment.PaymentResponseModel;
import com.oltpbenchmark.benchmarks.tpcc.service.PaymentService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@Validated
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    /**
     * TPC-C payment transaction endpoint using customer id.
     *
     * @param warehouseId The Warehouse id.
     * @param districtId  The district id.
     * @param customerId The customer's id.
     * @param payload The request payload.
     * @return The server response.
     */
    @PostMapping(value = "/warehouses/{w_id}/districts/{d_id}/customers/{c_id}/payments",
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PaymentResponseModel> proceedPaymentUsingCustomerId(
        @PathVariable(name = "w_id")
        @Min(value = 1)
        Integer warehouseId,
        @PathVariable(name = "d_id")
        @Min(value = 1)
        @Max(value = 10)
        Integer districtId,
        @PathVariable(name = "c_id")
        @Min(value = 0)
        Integer customerId,
        @Valid @RequestBody PaymentRequestModel payload
    ) {
        return ResponseEntity.ok(this.paymentService.paymentTransactionUsingCustomerId(warehouseId, districtId, customerId, payload));
    }

    /**
     * TPC-C payment transaction endpoint customer last name.
     *
     * @param warehouseId The Warehouse id.
     * @param districtId  The district id.
     * @param customerLastName The customer's last name.
     * @param payload The request payload.
     * @return The server response.
     */
    @PostMapping(value = "/warehouses/{w_id}/districts/{d_id}/payments",
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PaymentResponseModel> proceedPaymentUsingCustomerLastName(
        @PathVariable(name = "w_id")
        @Min(value = 1)
        Integer warehouseId,
        @PathVariable(name = "d_id")
        @Min(value = 1)
        @Max(value = 10)
        Integer districtId,
        @RequestParam(name = "c_last") @NotBlank String customerLastName,
        @Valid @RequestBody PaymentRequestModel payload
    ) {
        return ResponseEntity.ok(this.paymentService.paymentTransactionUsingCustomerLastName(warehouseId, districtId, customerLastName, payload));
    }
}
