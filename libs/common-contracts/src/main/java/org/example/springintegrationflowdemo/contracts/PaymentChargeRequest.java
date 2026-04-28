package org.example.springintegrationflowdemo.contracts;

import java.math.BigDecimal;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Запрос на списание средств.
 *
 * @param orderId идентификатор заказа
 * @param customerId идентификатор клиента
 * @param amount сумма к списанию
 * @param paymentToken учебный токен оплаты
 */
@Schema(description = "Запрос на списание средств по заказу")
public record PaymentChargeRequest(String orderId, String customerId, BigDecimal amount, String paymentToken) {
}
