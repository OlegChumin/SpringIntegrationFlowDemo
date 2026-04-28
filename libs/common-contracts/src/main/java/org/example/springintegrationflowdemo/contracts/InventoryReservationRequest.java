package org.example.springintegrationflowdemo.contracts;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Сообщение на резервирование одной позиции заказа в inventory-service.
 *
 * @param orderId идентификатор заказа
 * @param sku код товара
 * @param quantity запрошенное количество
 */
@Schema(description = "Запрос на резервирование конкретной товарной позиции")
public record InventoryReservationRequest(String orderId, String sku, int quantity) {
}
