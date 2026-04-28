package org.example.springintegrationflowdemo.contracts;

/**
 * Ответ payment-service после попытки возврата средств.
 *
 * @param orderId идентификатор заказа
 * @param status статус возврата
 * @param refundId идентификатор возврата при успехе
 * @param reason текстовое пояснение результата
 */
public record PaymentRefundResponse(
        String orderId,
        PaymentRefundStatus status,
        String refundId,
        String reason
) {
}
