package org.example.springintegrationflowdemo.contracts;

import java.time.OffsetDateTime;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Событие, которое отправляется в RabbitMQ для notification-service.
 *
 * @param orderId идентификатор заказа
 * @param eventType тип события, например {@code ORDER_COMPLETED}
 * @param message человекочитаемое описание события
 * @param correlationId корреляционный идентификатор интеграционного сценария
 * @param occurredAt момент формирования события
 */
@Schema(description = "Событие уведомления о результате обработки заказа")
public record NotificationEvent(
        String orderId,
        String eventType,
        String message,
        String correlationId,
        OffsetDateTime occurredAt
) {
}
