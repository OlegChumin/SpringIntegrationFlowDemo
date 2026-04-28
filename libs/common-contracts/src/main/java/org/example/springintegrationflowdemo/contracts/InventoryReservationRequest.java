package org.example.springintegrationflowdemo.contracts;

/**
 * Сообщение на резервирование одной позиции заказа в inventory-service.
 *
 * @param orderId идентификатор заказа
 * @param sku код товара
 * @param quantity запрошенное количество
 */
public record InventoryReservationRequest(String orderId, String sku, int quantity) {
}
