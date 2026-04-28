package org.example.springintegrationflowdemo.demopatterns.service;

import java.math.BigDecimal;
import java.util.List;

import org.example.springintegrationflowdemo.demopatterns.api.QuoteLineResponse;
import org.example.springintegrationflowdemo.demopatterns.api.QuoteResponse;
import org.springframework.integration.store.MessageGroup;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Service;

/**
 * Собирает ответы после splitter обратно в один результирующий объект.
 */
@Service
public class QuoteAggregationService {

    /**
     * Формирует финальный ответ из группы сообщений агрегатора.
     *
     * @param group группа сообщений, накопленная агрегатором
     * @return итоговый ответ для HTTP inbound gateway
     */
    public QuoteResponse build(MessageGroup group) {
        List<QuoteLineResponse> lines = group.getMessages().stream()
                .map(Message::getPayload)
                .map(QuoteLineResponse.class::cast)
                .toList();

        BigDecimal total = lines.stream()
                .map(QuoteLineResponse::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Message<?> first = group.getOne();
        String correlationId = first.getHeaders().get("flowCorrelationId", String.class);
        String customerId = first.getHeaders().get("customerId", String.class);

        return new QuoteResponse(correlationId, customerId, total, true,
                "Quote was calculated successfully", lines);
    }
}
