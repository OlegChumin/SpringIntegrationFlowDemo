package org.example.springintegrationflowdemo.orchestrator.service;

import org.example.springintegrationflowdemo.contracts.OrderResponse;
import org.example.springintegrationflowdemo.contracts.OrderStatus;
import org.example.springintegrationflowdemo.orchestrator.model.OrderProcessContext;
import org.springframework.stereotype.Service;

/**
 * Формирует финальный клиентский ответ из процессного контекста.
 */
@Service
public class OrderResponseFactory {

    /**
     * Формирует успешный ответ.
     *
     * @param context процессный контекст
     * @return финальный ответ клиенту
     */
    public OrderResponse completed(OrderProcessContext context) {
        return new OrderResponse(
                context.getOrderId(),
                context.getCorrelationId(),
                OrderStatus.COMPLETED,
                "Order completed successfully",
                context.getReservations(),
                context.getReleaseResponse(),
                context.getChargeResponse(),
                context.getRefundResponse(),
                context.getShipmentResponse()
        );
    }

    /**
     * Формирует ответ для отклоненного заказа без компенсации.
     *
     * @param context процессный контекст
     * @return финальный ответ клиенту
     */
    public OrderResponse rejected(OrderProcessContext context) {
        String message = context.getFailureReason() != null
                ? context.getFailureReason()
                : "Order was rejected because inventory reservation failed: " + context.reservationSummary();

        return new OrderResponse(
                context.getOrderId(),
                context.getCorrelationId(),
                OrderStatus.REJECTED,
                message,
                context.getReservations(),
                context.getReleaseResponse(),
                context.getChargeResponse(),
                context.getRefundResponse(),
                context.getShipmentResponse()
        );
    }

    /**
     * Формирует ответ после компенсирующих действий.
     *
     * @param context процессный контекст
     * @return финальный ответ клиенту
     */
    public OrderResponse compensated(OrderProcessContext context) {
        String message = context.getFailureReason() == null
                ? "Order was compensated"
                : "Order was compensated after failure: " + context.getFailureReason();

        return new OrderResponse(
                context.getOrderId(),
                context.getCorrelationId(),
                OrderStatus.COMPENSATED,
                message,
                context.getReservations(),
                context.getReleaseResponse(),
                context.getChargeResponse(),
                context.getRefundResponse(),
                context.getShipmentResponse()
        );
    }
}
