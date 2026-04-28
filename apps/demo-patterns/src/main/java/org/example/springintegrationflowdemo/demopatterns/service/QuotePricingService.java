package org.example.springintegrationflowdemo.demopatterns.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.example.springintegrationflowdemo.demopatterns.api.QuoteLineResponse;
import org.example.springintegrationflowdemo.demopatterns.model.CatalogEnrichedQuoteItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Рассчитывает стоимость строки предложения после этапа обогащения.
 */
@Service
public class QuotePricingService {

    private static final Logger log = LoggerFactory.getLogger(QuotePricingService.class);

    /**
     * Рассчитывает конечную цену по позиции с учетом учебной скидки.
     *
     * @param item обогащенная строка
     * @return рассчитанная итоговая строка предложения
     */
    public QuoteLineResponse price(CatalogEnrichedQuoteItem item) {
        log.info("Pricing quote item {}", item.sku());

        BigDecimal discountMultiplier = "gold".equalsIgnoreCase(item.loyaltyLevel())
                ? BigDecimal.valueOf(0.90)
                : BigDecimal.ONE;

        BigDecimal unitPrice = item.unitPrice().multiply(discountMultiplier).setScale(2, RoundingMode.HALF_UP);
        BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(item.quantity())).setScale(2, RoundingMode.HALF_UP);

        return new QuoteLineResponse(item.sku(), item.category(), item.quantity(), unitPrice, lineTotal);
    }
}
