package org.example.springintegrationflowdemo.orchestrator.service;

import java.util.List;

import org.example.springintegrationflowdemo.contracts.OrderResponse;
import org.example.springintegrationflowdemo.contracts.OrderStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.support.ErrorMessage;
import org.springframework.stereotype.Service;

/**
 * Превращает технические ошибки orchestrator flow в нормализованный ответ.
 */
@Service
public class OrchestratorErrorService {

    private static final Logger log = LoggerFactory.getLogger(OrchestratorErrorService.class);

    /**
     * Строит ответ клиенту по технической ошибке.
     *
     * @param message error message из Spring Integration
     * @return итоговый ответ клиенту
     */
    public OrderResponse toResponse(ErrorMessage message) {
        Throwable error = message.getPayload();
        Object correlationId = message.getHeaders().get("correlationId");
        log.error("Handling orchestrator technical error", error);
        return new OrderResponse(
                "n/a",
                correlationId == null ? "n/a" : correlationId.toString(),
                OrderStatus.REJECTED,
                "Technical error: " + error.getMessage(),
                List.of(),
                null,
                null,
                null,
                null
        );
    }
}
