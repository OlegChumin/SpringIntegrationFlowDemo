package org.example.springintegrationflowdemo.contracts;

/**
 * Описывает одну товарную позицию в заказе.
 *
 * @param sku уникальный код товара
 * @param quantity количество единиц товара
 */
public record OrderItemRequest(String sku, int quantity) {
}
