package org.example.springintegrationflowdemo.demopatterns.api;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Описывает одну позицию для расчета коммерческого предложения.
 *
 * @param sku код товара
 * @param quantity количество
 */
@Schema(description = "Одна строка входного запроса на расчет quote")
public record QuoteItemRequest(String sku, int quantity) {
}
