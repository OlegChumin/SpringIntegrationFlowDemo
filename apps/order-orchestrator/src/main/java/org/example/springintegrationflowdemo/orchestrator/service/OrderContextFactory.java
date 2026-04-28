package org.example.springintegrationflowdemo.orchestrator.service;

import java.util.UUID;

import org.example.springintegrationflowdemo.contracts.CreateOrderRequest;
import org.example.springintegrationflowdemo.orchestrator.model.OrderProcessContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Создает начальный процессный контекст для orchestrator flow.
 */
@Service
public class OrderContextFactory {

    private static final Logger log = LoggerFactory.getLogger(OrderContextFactory.class);

    /**
     * Превращает входной HTTP-запрос в стартовый payload интеграционного процесса.
     *
     * @param request входной запрос на создание заказа
     * @return стартовый процессный контекст
     */
    public OrderProcessContext create(CreateOrderRequest request) {
        String orderId = "ord-" + UUID.randomUUID();
        String correlationId = "corr-" + UUID.randomUUID();
        log.info("Creating process context for order {}", orderId);
        return OrderProcessContext.initial(orderId, correlationId, request);
    }
}
