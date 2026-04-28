package org.example.springintegrationflowdemo.demopatterns.api;

import java.util.List;

/**
 * Входной запрос на расчет предложения.
 *
 * @param customerId идентификатор клиента
 * @param loyaltyLevel учебный признак лояльности
 * @param items товарные позиции
 */
public record QuoteRequest(String customerId, String loyaltyLevel, List<QuoteItemRequest> items) {
}
