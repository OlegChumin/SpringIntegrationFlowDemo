package org.example.springintegrationflowdemo.demopatterns.api;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Входной запрос на расчет предложения.
 *
 * @param customerId идентификатор клиента
 * @param loyaltyLevel учебный признак лояльности
 * @param items товарные позиции
 */
@Schema(description = "Запрос на расчет коммерческого предложения по нескольким товарам")
public record QuoteRequest(String customerId, String loyaltyLevel, List<QuoteItemRequest> items) {
}
