package org.example.springintegrationflowdemo.demobasic.api;

import java.math.BigDecimal;

import org.example.springintegrationflowdemo.contracts.OrderPriority;

/**
 * Входная модель для локального демонстрационного flow.
 *
 * @param customerId идентификатор клиента
 * @param totalAmount сумма заказа
 * @param priority приоритет заказа
 * @param trustedCustomer признак доверенного клиента
 */
public record BasicOrderRequest(
        String customerId,
        BigDecimal totalAmount,
        OrderPriority priority,
        boolean trustedCustomer
) {
}
