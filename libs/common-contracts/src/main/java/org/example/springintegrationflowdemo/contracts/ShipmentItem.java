package org.example.springintegrationflowdemo.contracts;

/**
 * Позиция, передаваемая в shipping-service.
 *
 * @param sku код товара
 * @param quantity количество
 */
public record ShipmentItem(String sku, int quantity) {
}
