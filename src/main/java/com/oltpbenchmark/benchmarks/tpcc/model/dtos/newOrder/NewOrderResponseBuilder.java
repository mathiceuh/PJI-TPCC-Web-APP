/**
 * BSD 3-Clause License
 * Copyright (c) 2024, Anonymous Peer Review
 */

package com.oltpbenchmark.benchmarks.tpcc.model.dtos.newOrder;

import com.oltpbenchmark.benchmarks.tpcc.model.dtos.newOrder.response.success.AdditionalDataForNewOrderResponse;
import com.oltpbenchmark.benchmarks.tpcc.model.dtos.newOrder.response.success.NewOrderResponseModel;
import com.oltpbenchmark.benchmarks.tpcc.model.dtos.newOrder.response.error.NewOrderResponseModelOnUnprocessableNewOrderException;

public class NewOrderResponseBuilder {

    private NewOrderResponseBaseModel baseResponseModel;

    private AdditionalDataForNewOrderResponse additionalData;

    private String message;

    public NewOrderResponseBuilder(){}

    public NewOrderResponseBaseModel getBaseResponseModel() {
        return this.baseResponseModel;
    }

    public NewOrderResponseBuilder setBaseResponseModel(NewOrderResponseBaseModel baseResponseModel) {
        this.baseResponseModel = baseResponseModel;
        return this;
    }

    public AdditionalDataForNewOrderResponse getAdditionalData() {
        return this.additionalData;
    }

    public NewOrderResponseBuilder setAdditionalData(AdditionalDataForNewOrderResponse additionalData) {
        this.additionalData = additionalData;
        return this;
    }

    public String getMessage() {
        return this.message;
    }

    public NewOrderResponseBuilder setMessage(String message) {
        this.message = message;
        return this;
    }

    public NewOrderResponseModel buildSuccessResponse(){
        return new NewOrderResponseModel(this);
    }

    public NewOrderResponseModelOnUnprocessableNewOrderException buildUnprocessableNewOrderReponse(){
        return new NewOrderResponseModelOnUnprocessableNewOrderException(this);
    }

    @Override
    public String toString() {
        return this.getBaseResponseModel().toString() +
            (this.getAdditionalData() != null ? "," + this.getAdditionalData().toString() :"") +
            (this.getMessage() != null ? "," + this.getMessage() :"");
    }
}
