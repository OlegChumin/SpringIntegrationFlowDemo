package org.example.springintegrationflowdemo.orchestrator.service;

import java.time.OffsetDateTime;

import org.example.springintegrationflowdemo.contracts.NotificationEvent;
import org.example.springintegrationflowdemo.orchestrator.model.OrderProcessContext;
import org.springframework.stereotype.Service;

/**
 * Создает события уведомлений для RabbitMQ.
 */
@Service
public class NotificationEventFactory {

    /**
     * Формирует событие об успешном завершении заказа.
     *
     * @param context процессный контекст
     * @return доменное событие для очереди уведомлений
     */
    public NotificationEvent completed(OrderProcessContext context) {
        return event(context, "ORDER_COMPLETED", "Order completed successfully");
    }

    /**
     * Формирует событие об отклонении заказа.
     *
     * @param context процессный контекст
     * @return доменное событие для очереди уведомлений
     */
    public NotificationEvent rejected(OrderProcessContext context) {
        return event(context, "ORDER_REJECTED", context.getFailureReason() == null
                ? "Order was rejected"
                : context.getFailureReason());
    }

    /**
     * Формирует событие о компенсированном заказе.
     *
     * @param context процессный контекст
     * @return доменное событие для очереди уведомлений
     */
    public NotificationEvent compensated(OrderProcessContext context) {
        return event(context, "ORDER_COMPENSATED", context.getFailureReason() == null
                ? "Order was compensated"
                : context.getFailureReason());
    }

    private NotificationEvent event(OrderProcessContext context, String type, String message) {
        return new NotificationEvent(
                context.getOrderId(),
                type,
                message,
                context.getCorrelationId(),
                OffsetDateTime.now()
        );
    }
}
