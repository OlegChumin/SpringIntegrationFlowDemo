package org.example.springintegrationflowdemo.contracts;

import java.math.BigDecimal;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Компенсирующий запрос на возврат средств.
 *
 * @param orderId идентификатор заказа
 * @param transactionId идентификатор ранее успешной транзакции
 * @param amount сумма возврата
 * @param reason причина компенсации
 */
@Schema(description = "Запрос на возврат ранее успешно списанных средств")
public record PaymentRefundRequest(String orderId, String transactionId, BigDecimal amount, String reason) {
}
