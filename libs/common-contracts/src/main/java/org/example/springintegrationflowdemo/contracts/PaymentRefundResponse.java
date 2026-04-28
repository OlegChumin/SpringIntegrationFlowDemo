package org.example.springintegrationflowdemo.contracts;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Ответ payment-service после попытки возврата средств.
 *
 * @param orderId идентификатор заказа
 * @param status статус возврата
 * @param refundId идентификатор возврата при успехе
 * @param reason текстовое пояснение результата
 */
@Schema(description = "Результат попытки возврата средств")
public record PaymentRefundResponse(
        String orderId,
        PaymentRefundStatus status,
        String refundId,
        String reason
) {
}
