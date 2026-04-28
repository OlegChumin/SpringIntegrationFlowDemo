package org.example.springintegrationflowdemo.contracts;

/**
 * Ответ shipping-service после попытки создать отправление.
 *
 * @param orderId идентификатор заказа
 * @param shipmentId идентификатор отправления
 * @param carrier код или имя перевозчика
 * @param status итоговый статус
 * @param reason текстовое пояснение
 */
public record ShipmentResponse(
        String orderId,
        String shipmentId,
        String carrier,
        String status,
        String reason
) {
}
