package com.oltpbenchmark.benchmarks.tpcc.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.oltpbenchmark.benchmarks.tpcc.model.dtos.delivery.DeliveryRequestModel;
import com.oltpbenchmark.benchmarks.tpcc.model.dtos.newOrder.request.NewOrderRequestModel;
import com.oltpbenchmark.benchmarks.tpcc.model.dtos.payment.PaymentRequestModel;
import com.oltpbenchmark.benchmarks.tpcc.service.*;
import com.oltpbenchmark.exceptions.UnexpectedResultException;
import com.oltpbenchmark.exceptions.UnprocessableNewOrderException;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

@Controller
public class TpccGraphQLController {

    private final NewOrderService newOrderService;
    private final PaymentService paymentService;
    private final OrderStatusService orderStatusService;
    private final DeliveryService deliveryService;
    private final StockLevelService stockLevelService;
    private final ObjectMapper objectMapper;

    public TpccGraphQLController(
            NewOrderService newOrderService,
            PaymentService paymentService,
            OrderStatusService orderStatusService,
            DeliveryService deliveryService,
            StockLevelService stockLevelService,
            ObjectMapper objectMapper) {
        this.newOrderService = newOrderService;
        this.paymentService = paymentService;
        this.orderStatusService = orderStatusService;
        this.deliveryService = deliveryService;
        this.stockLevelService = stockLevelService;
        this.objectMapper = objectMapper;
    }

    @MutationMapping
    public String newOrder(@Argument Integer w_id, @Argument Integer d_id, @Argument String requestJson) throws Exception {
        NewOrderRequestModel request = objectMapper.readValue(requestJson, NewOrderRequestModel.class);
        try {
            Object res = newOrderService.newOrderTransaction(w_id, d_id, request).buildSuccessResponse();
            return objectMapper.writeValueAsString(res);
        } catch (UnprocessableNewOrderException e) {
            return objectMapper.writeValueAsString(e.getNewOrderResponseBuilder().buildUnprocessableNewOrderReponse());
        } catch (UnexpectedResultException e) {
            throw new RuntimeException(e);
        }
    }

    @MutationMapping
    public String payment(
            @Argument Integer w_id,
            @Argument Integer d_id,
            @Argument Integer c_id,
            @Argument String c_last,
            @Argument String requestJson) throws Exception {
        PaymentRequestModel request = objectMapper.readValue(requestJson, PaymentRequestModel.class);
        Object res;
        if (c_id != null) {
            res = paymentService.paymentTransactionUsingCustomerId(w_id, d_id, c_id, request);
        } else if (c_last != null) {
            res = paymentService.paymentTransactionUsingCustomerLastName(w_id, d_id, c_last, request);
        } else {
            throw new IllegalArgumentException("Either c_id or c_last must be provided");
        }
        return objectMapper.writeValueAsString(res);
    }

    @QueryMapping
    public String orderStatus(
            @Argument Integer w_id,
            @Argument Integer d_id,
            @Argument Integer c_id,
            @Argument String c_last) throws Exception {
        Object res;
        if (c_id != null) {
            res = orderStatusService.OrderStatusTransactionUsingCustomerId(w_id, d_id, c_id);
        } else if (c_last != null) {
            res = orderStatusService.OrderStatusTransactionUsingCustomerLastName(w_id, d_id, c_last);
        } else {
            throw new IllegalArgumentException("Either c_id or c_last must be provided");
        }
        return objectMapper.writeValueAsString(res);
    }

    @MutationMapping
    public String delivery(@Argument String requestJson) throws Exception {
        DeliveryRequestModel request = objectMapper.readValue(requestJson, DeliveryRequestModel.class);
        try {
            Object res = deliveryService.deliveryTransaction(request);
            return objectMapper.writeValueAsString(res);
        } catch (UnexpectedResultException e) {
            throw new RuntimeException(e);
        }
    }

    @QueryMapping
    public String stockLevel(
            @Argument Integer w_id,
            @Argument Integer d_id,
            @Argument Integer threshold) throws Exception {
        Object res = stockLevelService.stockLevelTransaction(w_id, d_id, threshold);
        return objectMapper.writeValueAsString(res);
    }
}
