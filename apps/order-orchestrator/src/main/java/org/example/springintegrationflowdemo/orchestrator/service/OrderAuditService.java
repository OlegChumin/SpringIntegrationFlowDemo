package org.example.springintegrationflowdemo.orchestrator.service;

import org.example.springintegrationflowdemo.orchestrator.model.OrderProcessContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Пишет аудит о прохождении заказа через orchestrator.
 */
@Service
public class OrderAuditService {

    private static final Logger log = LoggerFactory.getLogger(OrderAuditService.class);

    /**
     * Фиксирует факт старта обработки заказа.
     *
     * @param context процессный контекст заказа
     */
    public void logReceived(OrderProcessContext context) {
        log.info("Received order {} with correlation {}", context.getOrderId(), context.getCorrelationId());
    }
}
