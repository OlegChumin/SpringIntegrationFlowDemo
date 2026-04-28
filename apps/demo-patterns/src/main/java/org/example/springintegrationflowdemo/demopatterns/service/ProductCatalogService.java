package org.example.springintegrationflowdemo.demopatterns.service;

import java.math.BigDecimal;
import java.util.Map;

import org.example.springintegrationflowdemo.demopatterns.api.QuoteItemRequest;
import org.example.springintegrationflowdemo.demopatterns.model.CatalogEnrichedQuoteItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.MessageHeaders;
import org.springframework.stereotype.Service;

/**
 * Имитирует lookup в каталог и обогащает сообщение справочными данными.
 */
@Service
public class ProductCatalogService {

    private static final Logger log = LoggerFactory.getLogger(ProductCatalogService.class);

    private static final Map<String, CatalogEntry> CATALOG = Map.of(
            "BOOK-1", new CatalogEntry("books", BigDecimal.valueOf(20)),
            "LAPTOP-1", new CatalogEntry("electronics", BigDecimal.valueOf(1200)),
            "PEN-1", new CatalogEntry("office", BigDecimal.valueOf(3))
    );

    /**
     * Выполняет учебное content enrichment на основе SKU.
     *
     * @param item исходная строка из splitter
     * @param headers заголовки сообщения, из которых берутся данные исходного запроса
     * @return расширенная модель для последующего расчета
     */
    public CatalogEnrichedQuoteItem enrich(QuoteItemRequest item, MessageHeaders headers) {
        log.info("Enriching quote item {}", item.sku());

        if ("ERR-500".equalsIgnoreCase(item.sku())) {
            throw new IllegalArgumentException("Catalog lookup failed for SKU ERR-500");
        }

        CatalogEntry entry = CATALOG.getOrDefault(item.sku(), new CatalogEntry("misc", BigDecimal.TEN));
        return new CatalogEnrichedQuoteItem(
                headers.get("customerId", String.class),
                headers.get("loyaltyLevel", String.class),
                item.sku(),
                item.quantity(),
                entry.category(),
                entry.unitPrice()
        );
    }

    private record CatalogEntry(String category, BigDecimal unitPrice) {
    }
}
