package org.example.springintegrationflowdemo.orchestrator.service;

import org.example.springintegrationflowdemo.contracts.InventoryReleaseRequest;
import org.example.springintegrationflowdemo.contracts.InventoryReleaseResponse;
import org.example.springintegrationflowdemo.contracts.PaymentRefundRequest;
import org.example.springintegrationflowdemo.contracts.PaymentRefundResponse;
import org.example.springintegrationflowdemo.orchestrator.flow.OrderFlowHeaders;
import org.example.springintegrationflowdemo.orchestrator.model.OrderProcessContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.MessageHeaders;
import org.springframework.stereotype.Service;

/**
 * Готовит и собирает компенсирующие вызовы.
 */
@Service
public class CompensationFlowService {

    private static final Logger log = LoggerFactory.getLogger(CompensationFlowService.class);

    /**
     * Создает запрос на возврат средств.
     *
     * @param context контекст заказа
     * @return DTO для payment-service
     */
    public PaymentRefundRequest toRefundRequest(OrderProcessContext context) {
        log.info("Building refund request for order {}", context.getOrderId());
        return context.toRefundRequest();
    }

    /**
     * Возвращает результат refund-операции в контекст.
     *
     * @param response ответ payment-service
     * @param headers заголовки сообщения
     * @return обновленный контекст
     */
    public OrderProcessContext attachRefundResponse(PaymentRefundResponse response, MessageHeaders headers) {
        OrderProcessContext context = headers.get(OrderFlowHeaders.ORDER_CONTEXT, OrderProcessContext.class);
        log.info("Refund response received for order {}", context.getOrderId());
        return context.withRefundResponse(response);
    }

    /**
     * Создает запрос на снятие резервов.
     *
     * @param context контекст заказа
     * @return DTO для inventory-service
     */
    public InventoryReleaseRequest toReleaseRequest(OrderProcessContext context) {
        log.info("Building release request for order {}", context.getOrderId());
        return context.toReleaseRequest();
    }

    /**
     * Возвращает результат release-операции в контекст.
     *
     * @param response ответ inventory-service
     * @param headers заголовки сообщения
     * @return обновленный контекст
     */
    public OrderProcessContext attachReleaseResponse(InventoryReleaseResponse response, MessageHeaders headers) {
        OrderProcessContext context = headers.get(OrderFlowHeaders.ORDER_CONTEXT, OrderProcessContext.class);
        log.info("Inventory release response received for order {}", context.getOrderId());
        return context.withReleaseResponse(response);
    }
}
