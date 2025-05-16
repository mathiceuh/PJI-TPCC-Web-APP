/**
 * BSD 3-Clause License
 * Copyright (c) 2024, Anonymous Peer Review
 */

package com.oltpbenchmark.exceptions;

import com.oltpbenchmark.benchmarks.tpcc.model.dtos.newOrder.NewOrderResponseBuilder;

import java.io.Serial;

public class UnprocessableNewOrderException extends RuntimeException {
    @Serial
    private static final long serialVersionUID = -1L;

    private final NewOrderResponseBuilder newOrderResponseBuilder;

    public UnprocessableNewOrderException(NewOrderResponseBuilder newOrderResponseBuilder) {
        super();
        this.newOrderResponseBuilder = newOrderResponseBuilder;
    }

    public NewOrderResponseBuilder getNewOrderResponseBuilder() {
        return this.newOrderResponseBuilder;
    }

    @Override
    public String getMessage() {
        return this.getNewOrderResponseBuilder().getMessage();
    }
}
