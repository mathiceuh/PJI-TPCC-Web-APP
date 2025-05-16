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

package com.oltpbenchmark.benchmarks.tpcc.procedures;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.oltpbenchmark.benchmarks.tpcc.TPCCConfig;
import com.oltpbenchmark.benchmarks.tpcc.TPCCUtil;
import com.oltpbenchmark.benchmarks.tpcc.TPCCWorker;
import com.oltpbenchmark.benchmarks.tpcc.model.dtos.NewOrderRequestModel;
import com.oltpbenchmark.benchmarks.tpcc.model.dtos.NewOrderRequestModel.OrderLineModel;
import com.oltpbenchmark.exceptions.ProcedureException;
import com.oltpbenchmark.exceptions.UnexpectedResultException;
import com.oltpbenchmark.exceptions.UnprocessableNewOrderException;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

public class NewOrder extends TPCCProcedure {

    /*
     * The UNPROCESSABLE_ENTITY status code was not available in jakarta.ws.rs .
     */
    private static final int UNPROCESSABLE_ENTITY = 422;

    @Override
    public void run(HttpClient httpClient, Random gen, int terminalWarehouseID, int numWarehouses, int terminalDistrictLowerID, int terminalDistrictUpperID, String httpServerURL, TPCCWorker w) throws ProcedureException, IOException, InterruptedException {
        int districtID = TPCCUtil.randomNumber(terminalDistrictLowerID, terminalDistrictUpperID, gen);
        int customerID = TPCCUtil.getCustomerID(gen);
        int numItems = TPCCUtil.randomNumber(5, 15, gen);

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(httpServerURL + "/warehouses/" + terminalWarehouseID + "/districts/" + districtID + "/orders"))
            .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON)
            .header(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON)
            .POST(BodyPublishers.ofString(objectToJSONString(this.buildRequestModel(terminalWarehouseID, customerID, numItems, gen, numWarehouses))))
            .build();

        HttpResponse<String> response = httpClient.send(request, BodyHandlers.ofString());
        int returnCode = response.statusCode();

        if (returnCode != Response.Status.OK.getStatusCode()) {
            if(returnCode == UNPROCESSABLE_ENTITY) {
                throw new UnprocessableNewOrderException("Unprocessable entity");
            }
            else
                throw new UnexpectedResultException("Unexpected response status");
        }
    }

    private NewOrderRequestModel buildRequestModel(int terminalWarehouseID, int customerID, int numItems, Random gen, int numWarehouses) {
        NewOrderRequestModel requestModel = new NewOrderRequestModel();
        List<OrderLineModel> orderLines = new ArrayList<>();
        for (int i = 0; i < numItems; i++) {
            OrderLineModel orderLineModel = new OrderLineModel();
            orderLineModel.setOl_i_id(TPCCUtil.getItemID(gen));
            if (TPCCUtil.randomNumber(1, 100, gen) > 1) {
                orderLineModel.setOl_supply_w_id(terminalWarehouseID);
            }
            else {
                do {
                    orderLineModel.setOl_supply_w_id(TPCCUtil.randomNumber(1, numWarehouses, gen));
                }
                while (orderLineModel.getOl_supply_w_id() == terminalWarehouseID && numWarehouses > 1);
            }
            orderLineModel.setOl_quantity(TPCCUtil.randomNumber(1, 10, gen));
            orderLines.add(orderLineModel);
        }
        requestModel.setOrder_lines(orderLines);
        // we need to cause 1% of the new orders to be rolled back.
        if (TPCCUtil.randomNumber(1, 100, gen) == 1) {
            requestModel.getOrder_lines().get(numItems - 1).setOl_i_id(TPCCConfig.INVALID_ITEM_ID);
        }
        requestModel.setC_id(customerID);
        return requestModel;
    }
}
