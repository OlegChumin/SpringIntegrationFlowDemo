package org.example.springintegrationflowdemo.contracts;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Позиция, передаваемая в shipping-service.
 *
 * @param sku код товара
 * @param quantity количество
 */
@Schema(description = "Одна товарная позиция для формирования отправления")
public record ShipmentItem(String sku, int quantity) {
}
