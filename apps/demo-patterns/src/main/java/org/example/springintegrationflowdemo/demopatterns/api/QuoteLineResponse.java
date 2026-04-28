package org.example.springintegrationflowdemo.demopatterns.api;

import java.math.BigDecimal;

/**
 * Итог по одной строке коммерческого предложения.
 *
 * @param sku код товара
 * @param category категория товара
 * @param quantity количество
 * @param unitPrice цена за единицу
 * @param lineTotal итог по строке
 */
public record QuoteLineResponse(
        String sku,
        String category,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal lineTotal
) {
}
