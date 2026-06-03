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
/**
 * Ce contrôleur est l'équivalent du contrôleur REST, mais pour l'API GraphQL !
 * Au lieu de faire des GET/POST sur plusieurs URL, toutes les requêtes arrivent sur /graphql.
 * On utilise Jackson (ObjectMapper) pour "désérialiser" le JSON complexe en objets Java.
 */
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

    /**
     * Mutation : New-Order (Nouvelle Commande)
     * Reçoit le JSON complet d'une nouvelle commande sous forme de texte (String requestJson),
     * le transforme en objet Java (NewOrderRequestModel), puis lance la transaction SQL.
     */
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

    /**
     * Mutation : Payment (Paiement)
     * Identique au REST, on peut retrouver le client par ID (c_id) ou par nom de famille (c_last).
     */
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

    /**
     * Query : Order-Status (Statut de Commande)
     * C'est une Query (lecture seule) car on ne fait que lire le statut de la commande sans rien modifier en base.
     */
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

    /**
     * Mutation : Delivery (Livraison)
     * Modifie l'état des commandes pour les marquer comme "Livrées".
     */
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

    /**
     * Query : Stock-Level (Niveau de Stock)
     * Lecture simple pour compter combien d'articles sont sous le seuil critique.
     */
    @QueryMapping
    public String stockLevel(
            @Argument Integer w_id,
            @Argument Integer d_id,
            @Argument Integer threshold) throws Exception {
        Object res = stockLevelService.stockLevelTransaction(w_id, d_id, threshold);
        return objectMapper.writeValueAsString(res);
    }
}
