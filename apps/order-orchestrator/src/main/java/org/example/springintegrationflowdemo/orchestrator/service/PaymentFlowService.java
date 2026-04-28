package org.example.springintegrationflowdemo.orchestrator.service;

import org.example.springintegrationflowdemo.contracts.PaymentChargeRequest;
import org.example.springintegrationflowdemo.contracts.PaymentChargeResponse;
import org.example.springintegrationflowdemo.contracts.PaymentChargeStatus;
import org.example.springintegrationflowdemo.orchestrator.flow.OrderFlowHeaders;
import org.example.springintegrationflowdemo.orchestrator.model.OrderProcessContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.MessageHeaders;
import org.springframework.stereotype.Service;

/**
 * Готовит запросы в payment-service и возвращает их результаты в контекст.
 */
@Service
public class PaymentFlowService {

    private static final Logger log = LoggerFactory.getLogger(PaymentFlowService.class);

    /**
     * Превращает процессный контекст в запрос на списание.
     *
     * @param context процессный контекст
     * @return DTO для payment-service
     */
    public PaymentChargeRequest toChargeRequest(OrderProcessContext context) {
        log.info("Building charge request for order {}", context.getOrderId());
        return context.toChargeRequest();
    }

    /**
     * Добавляет результат списания в текущий контекст.
     *
     * @param response ответ payment-service
     * @param headers заголовки сообщения
     * @return обновленный контекст
     */
    public OrderProcessContext attachChargeResponse(PaymentChargeResponse response, MessageHeaders headers) {
        OrderProcessContext context = headers.get(OrderFlowHeaders.ORDER_CONTEXT, OrderProcessContext.class);
        OrderProcessContext updated = context.withChargeResponse(response);

        if (response.status() == PaymentChargeStatus.CHARGED) {
            log.info("Payment was charged for order {}", updated.getOrderId());
            return updated;
        }

        log.info("Payment was declined for order {}", updated.getOrderId());
        return updated.withFailureReason("Payment declined: " + response.reason());
    }
}
