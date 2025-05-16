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
import java.net.http.HttpResponse.BodyHandlers;
import java.util.Random;

import com.oltpbenchmark.benchmarks.tpcc.TPCCUtil;
import com.oltpbenchmark.benchmarks.tpcc.TPCCWorker;
import com.oltpbenchmark.benchmarks.tpcc.model.dtos.DeliveryRequestModel;
import com.oltpbenchmark.exceptions.UnexpectedResultException;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

public class Delivery extends TPCCProcedure {

    @Override
    public void run(HttpClient httpClient, Random gen, int terminalWarehouseID, int numWarehouses, int terminalDistrictLowerID, int terminalDistrictUpperID, String httpServerURL, TPCCWorker w) throws UnexpectedResultException, IOException, InterruptedException {
        int o_carrier_id = TPCCUtil.randomNumber(1, 10, gen);

        DeliveryRequestModel requestModel = new DeliveryRequestModel();
        requestModel.setO_carrier_id(o_carrier_id);
        requestModel.setDistrict_upper_id(terminalDistrictUpperID);
        requestModel.setW_id(terminalWarehouseID);

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(httpServerURL + "/deliveries"))
            .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON)
            .header(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON)
            .POST(BodyPublishers.ofString(objectToJSONString(requestModel)))
            .build();

        if(httpClient.send(request, BodyHandlers.ofString()).statusCode() != Response.Status.OK.getStatusCode()) {
            throw new UnexpectedResultException("Unexpected response status");
        }
    }
}