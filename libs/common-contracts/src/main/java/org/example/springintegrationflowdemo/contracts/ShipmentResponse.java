package org.example.springintegrationflowdemo.contracts;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Ответ shipping-service после попытки создать отправление.
 *
 * @param orderId идентификатор заказа
 * @param shipmentId идентификатор отправления
 * @param carrier код или имя перевозчика
 * @param status итоговый статус
 * @param reason текстовое пояснение
 */
@Schema(description = "Результат создания отправления")
public record ShipmentResponse(
        String orderId,
        String shipmentId,
        String carrier,
        String status,
        String reason
) {
}
