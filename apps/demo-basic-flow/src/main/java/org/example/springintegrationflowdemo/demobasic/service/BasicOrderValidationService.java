package org.example.springintegrationflowdemo.demobasic.service;

import java.math.BigDecimal;

import org.example.springintegrationflowdemo.demobasic.flow.BasicOrderCommand;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Содержит учебные правила валидации и допуска к обработке.
 */
@Component
public class BasicOrderValidationService {

    private static final Logger log = LoggerFactory.getLogger(BasicOrderValidationService.class);

    /**
     * Проверяет, допускается ли заказ к дальнейшей обработке.
     *
     * @param command внутренняя команда заказа
     * @return {@code true}, если заказ можно вести дальше по flow
     */
    public boolean isAllowed(BasicOrderCommand command) {
        boolean allowed = command.customerId() != null
                && !command.customerId().isBlank()
                && command.totalAmount() != null
                && command.totalAmount().compareTo(BigDecimal.ZERO) > 0
                && ("AUTO_APPROVE".equals(command.riskLevel()) || command.trustedCustomer());

        log.info("Validation result for customer {} is {}", command.customerId(), allowed);
        return allowed;
    }
}
