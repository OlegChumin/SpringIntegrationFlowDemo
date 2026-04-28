package org.example.springintegrationflowdemo.demopatterns.api;

import java.math.BigDecimal;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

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
@Schema(description = "Итоговый результат split/aggregate сценария расчета quote")
public record QuoteResponse(
        String correlationId,
        String customerId,
        BigDecimal totalAmount,
        boolean successful,
        String message,
        List<QuoteLineResponse> lines
) {
}
