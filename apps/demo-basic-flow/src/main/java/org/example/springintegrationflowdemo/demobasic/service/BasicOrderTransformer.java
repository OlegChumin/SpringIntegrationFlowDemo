package org.example.springintegrationflowdemo.demobasic.service;

import java.math.BigDecimal;

import org.example.springintegrationflowdemo.demobasic.api.BasicOrderRequest;
import org.example.springintegrationflowdemo.demobasic.flow.BasicOrderCommand;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Преобразует внешний запрос во внутреннюю команду flow.
 */
@Component
public class BasicOrderTransformer {

    private static final Logger log = LoggerFactory.getLogger(BasicOrderTransformer.class);

    /**
     * Выполняет нормализацию входного запроса и вычисляет базовый риск-профиль.
     *
     * @param request исходный внешний DTO
     * @return внутренняя команда для следующих шагов flow
     */
    public BasicOrderCommand transform(BasicOrderRequest request) {
        log.info("Transforming incoming basic order for customer {}", request.customerId());

        if ("explode".equalsIgnoreCase(request.customerId())) {
            throw new IllegalStateException("Demo transformer failure was requested");
        }

        String riskLevel = request.totalAmount().compareTo(BigDecimal.valueOf(10_000)) > 0
                ? "MANUAL_REVIEW"
                : "AUTO_APPROVE";

        return new BasicOrderCommand(
                request.customerId(),
                request.totalAmount(),
                request.priority(),
                request.trustedCustomer(),
                riskLevel
        );
    }
}
