/**
 * BSD 3-Clause License
 * Copyright (c) 2024, Anonymous Peer Review
 */

package com.oltpbenchmark.benchmarks.tpcc.controller;

import com.oltpbenchmark.benchmarks.tpcc.model.dtos.newOrder.request.NewOrderRequestModel;
import com.oltpbenchmark.benchmarks.tpcc.model.dtos.newOrder.response.success.NewOrderResponseModel;
import com.oltpbenchmark.benchmarks.tpcc.model.dtos.newOrder.response.error.NewOrderResponseModelOnUnprocessableNewOrderException;
import com.oltpbenchmark.benchmarks.tpcc.service.NewOrderService;
import com.oltpbenchmark.exceptions.UnprocessableNewOrderException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@Validated
public class NewOrderController {

    private final NewOrderService newOrderService;

    public NewOrderController(NewOrderService newOrderService) {
        this.newOrderService = newOrderService;
    }

    /**
     * TPC-C new-order transaction endpoint.
     *
     * @param warehouseId The id of the warehouse associated to the current "TPC-C terminal"
     * i.e. the terminal where the new order is created.
     * @param districtId  The id of the district associated to the current "TPC-C terminal"
     * i.e. the terminal where the new order is created.
     * @param payload The new order information.
     * @return The server response.
     */
    @PostMapping(value = "/warehouses/{w_id}/districts/{d_id}/orders",
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<NewOrderResponseModel> proceedNewOrderTransaction(
        @PathVariable(name = "w_id")
        @Min(value = 1)
        Integer warehouseId,
        @PathVariable(name = "d_id")
        @Min(value = 1)
        @Max(value = 10)
        Integer districtId,
        @Valid @RequestBody NewOrderRequestModel payload
    ) {
        return ResponseEntity.ok(this.newOrderService.newOrderTransaction(warehouseId, districtId, payload).buildSuccessResponse());
    }

    /**
     * This method generates the server response when the new order cannot be proceeded.
     * @return The server response.
     */
    @ExceptionHandler({
        UnprocessableNewOrderException.class,
    })
    public ResponseEntity<NewOrderResponseModelOnUnprocessableNewOrderException> handleUserAbortException(UnprocessableNewOrderException unprocessableNewOrderException) {
        return ResponseEntity.unprocessableEntity().body(unprocessableNewOrderException.getNewOrderResponseBuilder().buildUnprocessableNewOrderReponse());
    }
}
