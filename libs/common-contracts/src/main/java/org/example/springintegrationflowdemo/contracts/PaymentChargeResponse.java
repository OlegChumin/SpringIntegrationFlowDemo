package org.example.springintegrationflowdemo.contracts;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Ответ payment-service после попытки списания.
 *
 * @param orderId идентификатор заказа
 * @param status статус операции списания
 * @param transactionId идентификатор транзакции при успехе
 * @param reason текстовое пояснение результата
 */
@Schema(description = "Результат попытки списания средств")
public record PaymentChargeResponse(
        String orderId,
        PaymentChargeStatus status,
        String transactionId,
        String reason
) {
}
