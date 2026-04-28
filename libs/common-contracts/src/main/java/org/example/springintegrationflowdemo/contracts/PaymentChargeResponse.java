package org.example.springintegrationflowdemo.contracts;

/**
 * Ответ payment-service после попытки списания.
 *
 * @param orderId идентификатор заказа
 * @param status статус операции списания
 * @param transactionId идентификатор транзакции при успехе
 * @param reason текстовое пояснение результата
 */
public record PaymentChargeResponse(
        String orderId,
        PaymentChargeStatus status,
        String transactionId,
        String reason
) {
}
