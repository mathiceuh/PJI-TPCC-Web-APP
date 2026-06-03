package com.oltpbenchmark.benchmarks.tpcc.controller;

import com.oltpbenchmark.benchmarks.tpcc.model.dtos.delivery.DeliveryRequestModel;
import com.oltpbenchmark.benchmarks.tpcc.model.dtos.delivery.DeliveryResponseModel;
import com.oltpbenchmark.benchmarks.tpcc.model.dtos.newOrder.NewOrderResponseBuilder;
import com.oltpbenchmark.benchmarks.tpcc.model.dtos.newOrder.request.NewOrderRequestModel;
import com.oltpbenchmark.benchmarks.tpcc.model.dtos.orderStatus.OrderStatusResponseModel;
import com.oltpbenchmark.benchmarks.tpcc.model.dtos.payment.PaymentRequestModel;
import com.oltpbenchmark.benchmarks.tpcc.model.dtos.payment.PaymentResponseModel;
import com.oltpbenchmark.benchmarks.tpcc.model.dtos.stocklevel.StockLevelResponseModel;
import com.oltpbenchmark.benchmarks.tpcc.service.*;
import com.oltpbenchmark.exceptions.UnexpectedResultException;
import com.oltpbenchmark.exceptions.UnprocessableNewOrderException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tpcc")
/**
 * Ce contrôleur est la "Porte d'entrée REST" de notre application.
 * Il reçoit les requêtes HTTP envoyées par l'injecteur (BenchBase)
 * et les redirige vers le moteur interne (les Services) qui va faire les calculs SQL.
 */
public class TpccRestController {

    private final NewOrderService newOrderService;
    private final PaymentService paymentService;
    private final OrderStatusService orderStatusService;
    private final DeliveryService deliveryService;
    private final StockLevelService stockLevelService;

    public TpccRestController(
            NewOrderService newOrderService,
            PaymentService paymentService,
            OrderStatusService orderStatusService,
            DeliveryService deliveryService,
            StockLevelService stockLevelService) {
        this.newOrderService = newOrderService;
        this.paymentService = paymentService;
        this.orderStatusService = orderStatusService;
        this.deliveryService = deliveryService;
        this.stockLevelService = stockLevelService;
    }

    /**
     * Scénario 1 : New-Order (Nouvelle Commande)
     * Reçoit une requête POST pour créer une toute nouvelle commande dans un entrepôt.
     * C'est l'opération la plus fréquente et la plus lourde du test.
     */
    @PostMapping("/new-order")
    public Object newOrder(
            @RequestParam Integer w_id,
            @RequestParam Integer d_id,
            @RequestBody NewOrderRequestModel request) {
        try {
            return newOrderService.newOrderTransaction(w_id, d_id, request).buildSuccessResponse();
        } catch (UnprocessableNewOrderException e) {
            return e.getNewOrderResponseBuilder().buildUnprocessableNewOrderReponse();
        } catch (UnexpectedResultException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Scénario 2 : Payment (Paiement)
     * Reçoit une requête POST pour enregistrer le paiement d'un client.
     * Le client peut être trouvé par son ID (c_id) ou par son nom de famille (c_last).
     */
    @PostMapping("/payment")
    public PaymentResponseModel payment(
            @RequestParam Integer w_id,
            @RequestParam Integer d_id,
            @RequestParam(required = false) Integer c_id,
            @RequestParam(required = false) String c_last,
            @RequestBody PaymentRequestModel request) {
        if (c_id != null) {
            return paymentService.paymentTransactionUsingCustomerId(w_id, d_id, c_id, request);
        } else if (c_last != null) {
            return paymentService.paymentTransactionUsingCustomerLastName(w_id, d_id, c_last, request);
        }
        throw new IllegalArgumentException("Either c_id or c_last must be provided");
    }

    /**
     * Scénario 3 : Order-Status (Statut de Commande)
     * Reçoit une requête GET (lecture seule) pour vérifier l'état de la dernière commande d'un client.
     */
    @GetMapping("/order-status")
    public OrderStatusResponseModel orderStatus(
            @RequestParam Integer w_id,
            @RequestParam Integer d_id,
            @RequestParam(required = false) Integer c_id,
            @RequestParam(required = false) String c_last) {
        if (c_id != null) {
            return orderStatusService.OrderStatusTransactionUsingCustomerId(w_id, d_id, c_id);
        } else if (c_last != null) {
            return orderStatusService.OrderStatusTransactionUsingCustomerLastName(w_id, d_id, c_last);
        }
        throw new IllegalArgumentException("Either c_id or c_last must be provided");
    }

    /**
     * Scénario 4 : Delivery (Livraison)
     * Reçoit une requête POST pour traiter la livraison de plusieurs commandes en attente
     * (traitement par lot / batch).
     */
    @PostMapping("/delivery")
    public DeliveryResponseModel delivery(@RequestBody DeliveryRequestModel request) {
        try {
            return deliveryService.deliveryTransaction(request);
        } catch (UnexpectedResultException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Scénario 5 : Stock-Level (Niveau de Stock)
     * Reçoit une requête GET (lecture seule) pour vérifier si les stocks d'un entrepôt
     * sont passés sous un certain seuil (threshold).
     */
    @GetMapping("/stock-level")
    public StockLevelResponseModel stockLevel(
            @RequestParam Integer w_id,
            @RequestParam Integer d_id,
            @RequestParam Integer threshold) {
        return stockLevelService.stockLevelTransaction(w_id, d_id, threshold);
    }
}
