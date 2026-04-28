package org.example.springintegrationflowdemo.contracts;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Описывает одну товарную позицию в заказе.
 *
 * @param sku уникальный код товара
 * @param quantity количество единиц товара
 */
@Schema(description = "Одна товарная позиция в заказе")
public record OrderItemRequest(String sku, int quantity) {
}
