package org.example.springintegrationflowdemo.contracts;

import java.util.List;

/**
 * Запрос на создание отправления.
 *
 * @param orderId идентификатор заказа
 * @param customerId идентификатор клиента
 * @param shippingAddress адрес доставки
 * @param items список товаров для отгрузки
 * @param priority приоритет доставки
 */
public record ShipmentRequest(
        String orderId,
        String customerId,
        String shippingAddress,
        List<ShipmentItem> items,
        OrderPriority priority
) {
}
