package org.example.springintegrationflowdemo.demopatterns.api;

/**
 * Описывает одну позицию для расчета коммерческого предложения.
 *
 * @param sku код товара
 * @param quantity количество
 */
public record QuoteItemRequest(String sku, int quantity) {
}
