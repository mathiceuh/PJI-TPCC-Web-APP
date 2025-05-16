/**
 * BSD 3-Clause License
 * Copyright (c) 2024, Anonymous Peer Review
 */

package com.oltpbenchmark.benchmarks.tpcc.controller;

import com.oltpbenchmark.benchmarks.tpcc.model.dtos.delivery.DeliveryRequestModel;
import com.oltpbenchmark.benchmarks.tpcc.model.dtos.delivery.DeliveryResponseModel;
import com.oltpbenchmark.benchmarks.tpcc.service.DeliveryService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DeliveryController {

    private final DeliveryService deliveryService;

    public DeliveryController(DeliveryService deliveryService) {
        this.deliveryService = deliveryService;
    }

    /**
     * TPC-C delivery transaction endpoint.
     *
     * @param payload The request payload.
     * @return The server response.
     */
    @PostMapping(value = "/deliveries",
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<DeliveryResponseModel> deliverOrders(@Valid @RequestBody DeliveryRequestModel payload) {
        return ResponseEntity.ok(this.deliveryService.deliveryTransaction(payload));
    }
}
