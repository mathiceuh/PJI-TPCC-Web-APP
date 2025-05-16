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

import com.oltpbenchmark.benchmarks.tpcc.TPCCConfig;
import com.oltpbenchmark.benchmarks.tpcc.TPCCUtil;
import com.oltpbenchmark.benchmarks.tpcc.TPCCWorker;
import com.oltpbenchmark.benchmarks.tpcc.model.dtos.PaymentRequestModel;
import com.oltpbenchmark.exceptions.UnexpectedResultException;

import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

public class Payment extends TPCCProcedure {

    @Override
    public void run(HttpClient httpClient, Random gen, int terminalWarehouseID, int numWarehouses, int terminalDistrictLowerID, int terminalDistrictUpperID, String httpServerURL, TPCCWorker w) throws UnexpectedResultException, IOException, InterruptedException {
        int terminalDistrictID = TPCCUtil.randomNumber(terminalDistrictLowerID, terminalDistrictUpperID, gen);
        float paymentAmount = (float) (TPCCUtil.randomNumber(100, 500000, gen) / 100.0);
        int x = TPCCUtil.randomNumber(1, 100, gen);
        int customerDistrictID = getCustomerDistrictId(gen, terminalDistrictID, x);
        int customerWarehouseID = getCustomerWarehouseID(gen, terminalWarehouseID, numWarehouses, x);

        String uri = httpServerURL + "/warehouses/" + terminalWarehouseID + "/districts/" + terminalDistrictID;

        if (TPCCUtil.randomNumber(1, 100, gen) <= 60) {
            uri += "/payments?c_last=" + TPCCUtil.getNonUniformRandomLastNameForRun(gen);
        } else {
            uri += "/customers/" + TPCCUtil.getCustomerID(gen) + "/payments";
        }

        PaymentRequestModel requestModel = new PaymentRequestModel();
        requestModel.setH_amount(paymentAmount);
        requestModel.setC_d_id(customerDistrictID);
        requestModel.setC_w_id(customerWarehouseID);

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(uri))
            .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON)
            .header(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON)
            .POST(BodyPublishers.ofString(objectToJSONString(requestModel)))
            .build();

        if(httpClient.send(request, BodyHandlers.ofString()).statusCode() != Response.Status.OK.getStatusCode()) {
            throw new UnexpectedResultException("Unexpected response status");
        }
    }

    private int getCustomerWarehouseID(Random gen, int w_id, int numWarehouses, int x) {
        int customerWarehouseID;
        if (x <= 85) {
            customerWarehouseID = w_id;
        } else {
            do {
                customerWarehouseID = TPCCUtil.randomNumber(1, numWarehouses, gen);
            }
            while (customerWarehouseID == w_id && numWarehouses > 1);
        }
        return customerWarehouseID;
    }

    private int getCustomerDistrictId(Random gen, int districtID, int x) {
        if (x <= 85) {
            return districtID;
        } else {
            return TPCCUtil.randomNumber(1, TPCCConfig.configDistPerWhse, gen);
        }
    }
}
