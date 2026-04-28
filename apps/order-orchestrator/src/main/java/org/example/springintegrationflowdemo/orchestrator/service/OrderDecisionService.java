package org.example.springintegrationflowdemo.orchestrator.service;

import org.example.springintegrationflowdemo.orchestrator.model.OrderProcessContext;
import org.springframework.stereotype.Service;

/**
 * Содержит правила маршрутизации между основными ветками оркестрации.
 */
@Service
public class OrderDecisionService {

    /**
     * Выбирает следующую ветку после резервирования.
     *
     * @param context контекст заказа
     * @return имя ветки
     */
    public String afterReservations(OrderProcessContext context) {
        return context.allReservationsSuccessful() ? "payment" : "inventoryRejected";
    }

    /**
     * Выбирает следующую ветку после оплаты.
     *
     * @param context контекст заказа
     * @return имя ветки
     */
    public String afterPayment(OrderProcessContext context) {
        return context.paymentSuccessful() ? "shipping" : "paymentCompensation";
    }

    /**
     * Выбирает следующую ветку после отгрузки.
     *
     * @param context контекст заказа
     * @return имя ветки
     */
    public String afterShipment(OrderProcessContext context) {
        return context.shipmentSuccessful() ? "success" : "shippingCompensation";
    }
}
