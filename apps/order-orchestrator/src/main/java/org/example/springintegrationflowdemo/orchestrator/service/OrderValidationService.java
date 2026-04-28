package org.example.springintegrationflowdemo.orchestrator.service;

import java.math.BigDecimal;

import org.example.springintegrationflowdemo.orchestrator.model.OrderProcessContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Выполняет базовую валидацию входного заказа до начала внешних вызовов.
 */
@Service
public class OrderValidationService {

    private static final Logger log = LoggerFactory.getLogger(OrderValidationService.class);

    /**
     * Проверяет корректность заказа и возвращает тот же контекст для продолжения flow.
     *
     * @param context процессный контекст заказа
     * @return тот же контекст, если валидация успешна
     */
    public OrderProcessContext validate(OrderProcessContext context) {
        log.info("Validating order {}", context.getOrderId());

        if (context.getRequest().customerId() == null || context.getRequest().customerId().isBlank()) {
            throw new IllegalArgumentException("Customer id must not be blank");
        }
        if (context.getRequest().items() == null || context.getRequest().items().isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one item");
        }
        if (context.getRequest().totalAmount() == null
                || context.getRequest().totalAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Total amount must be positive");
        }
        if (context.getRequest().priority() == null) {
            throw new IllegalArgumentException("Order priority must be provided");
        }

        return context;
    }
}
