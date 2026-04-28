package org.example.springintegrationflowdemo.contracts;

import java.math.BigDecimal;

/**
 * Запрос на списание средств.
 *
 * @param orderId идентификатор заказа
 * @param customerId идентификатор клиента
 * @param amount сумма к списанию
 * @param paymentToken учебный токен оплаты
 */
public record PaymentChargeRequest(String orderId, String customerId, BigDecimal amount, String paymentToken) {
}
