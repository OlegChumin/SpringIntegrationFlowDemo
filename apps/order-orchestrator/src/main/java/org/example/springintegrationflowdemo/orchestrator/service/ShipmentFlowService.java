package org.example.springintegrationflowdemo.orchestrator.service;

import org.example.springintegrationflowdemo.contracts.ShipmentRequest;
import org.example.springintegrationflowdemo.contracts.ShipmentResponse;
import org.example.springintegrationflowdemo.orchestrator.flow.OrderFlowHeaders;
import org.example.springintegrationflowdemo.orchestrator.model.OrderProcessContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.MessageHeaders;
import org.springframework.stereotype.Service;

/**
 * Готовит запросы в shipping-service и возвращает результат в процессный контекст.
 */
@Service
public class ShipmentFlowService {

    private static final Logger log = LoggerFactory.getLogger(ShipmentFlowService.class);

    /**
     * Создает DTO для shipping-service.
     *
     * @param context текущий процессный контекст
     * @return запрос на создание отправления
     */
    public ShipmentRequest toShipmentRequest(OrderProcessContext context) {
        log.info("Building shipment request for order {}", context.getOrderId());
        return context.toShipmentRequest();
    }

    /**
     * Возвращает результат shipping-service обратно в контекст.
     *
     * @param response ответ shipping-service
     * @param headers заголовки сообщения
     * @return обновленный контекст
     */
    public OrderProcessContext attachShipmentResponse(ShipmentResponse response, MessageHeaders headers) {
        OrderProcessContext context = headers.get(OrderFlowHeaders.ORDER_CONTEXT, OrderProcessContext.class);
        OrderProcessContext updated = context.withShipmentResponse(response);

        if ("CREATED".equalsIgnoreCase(response.status())) {
            log.info("Shipment was created for order {}", updated.getOrderId());
            return updated;
        }

        log.info("Shipment failed for order {}", updated.getOrderId());
        return updated.withFailureReason("Shipment failed: " + response.reason());
    }
}
