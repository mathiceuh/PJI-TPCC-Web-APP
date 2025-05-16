/**
 * BSD 3-Clause License
 * Copyright (c) 2024, Anonymous Peer Review
 */

package com.oltpbenchmark.benchmarks.tpcc.controller;

import com.oltpbenchmark.benchmarks.tpcc.model.dtos.stocklevel.StockLevelResponseModel;
import com.oltpbenchmark.benchmarks.tpcc.service.StockLevelService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
public class StockLevelController {

    private final StockLevelService stockLevelService;

    public StockLevelController(StockLevelService stockLevelService) {
        this.stockLevelService = stockLevelService;
    }

    /**
     * TPC-C stock-level transaction endpoint.
     *
     * @param warehouseId The id of the warehouse associated to the current "TPC-C terminal"
     * i.e. the terminal where the stock level should be checked.
     * @param districtId  The id of the district associated to the current "TPC-C terminal"
     * i.e. the terminal where the stock level should be checked.
     * @param threshold   The threshold of minimum quantity in stock.
     * @return The server response.
     */
    @GetMapping(value = "warehouses/{w_id}/districts/{d_id}/stocks",
        consumes = MediaType.ALL_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<StockLevelResponseModel> getStockLevel(
        @PathVariable(name = "w_id")
        @Min(value = 1)
        Integer warehouseId,
        @PathVariable(name = "d_id")
        @Min(value = 1)
        @Max(value = 10)
        Integer districtId,
        @RequestParam(name = "threshold")
        @Min(value = 10)
        @Max(value = 20)
        Integer threshold
    ) {
        return ResponseEntity.ok(this.stockLevelService.stockLevelTransaction(warehouseId, districtId, threshold));
    }
}
