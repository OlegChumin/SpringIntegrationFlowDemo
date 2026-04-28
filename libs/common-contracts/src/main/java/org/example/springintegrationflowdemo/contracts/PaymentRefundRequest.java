package org.example.springintegrationflowdemo.contracts;

import java.math.BigDecimal;

/**
 * Компенсирующий запрос на возврат средств.
 *
 * @param orderId идентификатор заказа
 * @param transactionId идентификатор ранее успешной транзакции
 * @param amount сумма возврата
 * @param reason причина компенсации
 */
public record PaymentRefundRequest(String orderId, String transactionId, BigDecimal amount, String reason) {
}
