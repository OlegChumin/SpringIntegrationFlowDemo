package org.example.springintegrationflowdemo.demopatterns.api;

import java.math.BigDecimal;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Итог по одной строке коммерческого предложения.
 *
 * @param sku код товара
 * @param category категория товара
 * @param quantity количество
 * @param unitPrice цена за единицу
 * @param lineTotal итог по строке
 */
@Schema(description = "Рассчитанная строка коммерческого предложения")
public record QuoteLineResponse(
        String sku,
        String category,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal lineTotal
) {
}
