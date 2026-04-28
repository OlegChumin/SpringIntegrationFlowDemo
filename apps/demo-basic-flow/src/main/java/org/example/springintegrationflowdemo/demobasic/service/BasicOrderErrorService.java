package org.example.springintegrationflowdemo.demobasic.service;

import org.example.springintegrationflowdemo.demobasic.api.BasicOrderResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.ErrorMessage;
import org.springframework.stereotype.Component;

/**
 * Превращает техническую ошибку flow в нормальный учебный ответ.
 */
@Component
public class BasicOrderErrorService {

    private static final Logger log = LoggerFactory.getLogger(BasicOrderErrorService.class);

    /**
     * Строит ответ из {@link ErrorMessage}, чтобы показать поведение
     * {@code errorChannel} в request-reply сценарии.
     *
     * @param message сообщение об ошибке
     * @return нормализованный ответ для вызывающей стороны
     */
    public BasicOrderResponse build(ErrorMessage message) {
        String correlationId = extractCorrelationId(message);
        Throwable payload = message.getPayload();
        log.error("Handling error on basic flow for correlation {}", correlationId, payload);
        return new BasicOrderResponse(correlationId, "error", false,
                "Technical error: " + payload.getMessage());
    }

    private String extractCorrelationId(ErrorMessage message) {
        Object fromHeaders = message.getHeaders().get("correlationId");
        if (fromHeaders != null) {
            return fromHeaders.toString();
        }

        Object original = message.getHeaders().get("originalMessage");
        if (original instanceof Message<?> originalMessage) {
            Object correlation = originalMessage.getHeaders().get("correlationId");
            if (correlation != null) {
                return correlation.toString();
            }
        }

        return "n/a";
    }
}
