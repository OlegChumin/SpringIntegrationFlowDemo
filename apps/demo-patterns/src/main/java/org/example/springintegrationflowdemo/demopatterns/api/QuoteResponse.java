package org.example.springintegrationflowdemo.demopatterns.api;

import java.math.BigDecimal;
import java.util.List;

/**
 * Ответ на расчет коммерческого предложения.
 *
 * @param correlationId корреляционный идентификатор flow
 * @param customerId идентификатор клиента
 * @param totalAmount общая сумма
 * @param successful флаг успешного завершения расчета
 * @param message итоговое сообщение
 * @param lines строки рассчитанного предложения
 */
public record QuoteResponse(
        String correlationId,
        String customerId,
        BigDecimal totalAmount,
        boolean successful,
        String message,
        List<QuoteLineResponse> lines
) {
}
