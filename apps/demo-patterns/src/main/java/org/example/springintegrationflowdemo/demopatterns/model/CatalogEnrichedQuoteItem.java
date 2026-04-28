package org.example.springintegrationflowdemo.demopatterns.model;

import java.math.BigDecimal;

/**
 * Промежуточная модель после шага обогащения каталожными данными.
 *
 * @param customerId идентификатор клиента
 * @param loyaltyLevel признак лояльности
 * @param sku код товара
 * @param quantity количество
 * @param category категория товара
 * @param unitPrice базовая цена
 */
public record CatalogEnrichedQuoteItem(
        String customerId,
        String loyaltyLevel,
        String sku,
        int quantity,
        String category,
        BigDecimal unitPrice
) {
}
