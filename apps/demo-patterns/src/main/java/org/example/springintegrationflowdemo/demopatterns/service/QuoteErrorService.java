package org.example.springintegrationflowdemo.demopatterns.service;

import java.math.BigDecimal;
import java.util.List;

import org.example.springintegrationflowdemo.demopatterns.api.QuoteResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.support.ErrorMessage;
import org.springframework.stereotype.Service;

/**
 * Нормализует ошибки HTTP inbound gateway в понятный учебный ответ.
 */
@Service
public class QuoteErrorService {

    private static final Logger log = LoggerFactory.getLogger(QuoteErrorService.class);

    /**
     * Строит error-response для клиента.
     *
     * @param message сообщение об ошибке
     * @return нормализованный отрицательный ответ
     */
    public QuoteResponse toResponse(ErrorMessage message) {
        String correlationId = message.getHeaders().get("flowCorrelationId", String.class);
        Throwable error = message.getPayload();
        log.error("Handling quote flow error for correlation {}", correlationId, error);
        return new QuoteResponse(correlationId, "unknown", BigDecimal.ZERO, false,
                "Technical error: " + error.getMessage(), List.of());
    }
}
