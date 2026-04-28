package org.example.springintegrationflowdemo.demobasic.service;

import org.example.springintegrationflowdemo.demobasic.api.BasicOrderResponse;
import org.example.springintegrationflowdemo.demobasic.flow.BasicOrderCommand;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.MessageHeaders;
import org.springframework.stereotype.Component;

/**
 * Имитирует бизнес-обработчики, которые вызываются service activator-ами.
 */
@Component
public class BasicOrderService {

    private static final Logger log = LoggerFactory.getLogger(BasicOrderService.class);

    /**
     * Обрабатывает срочный заказ.
     *
     * @param command внутренняя команда заказа
     * @param headers заголовки сообщения
     * @return итоговый ответ flow
     */
    public BasicOrderResponse approveExpress(BasicOrderCommand command, MessageHeaders headers) {
        log.info("Approving express order for customer {}", command.customerId());
        return new BasicOrderResponse(header(headers, "correlationId"), "express", true,
                "Express order was approved");
    }

    /**
     * Обрабатывает стандартный заказ.
     *
     * @param command внутренняя команда заказа
     * @param headers заголовки сообщения
     * @return итоговый ответ flow
     */
    public BasicOrderResponse approveStandard(BasicOrderCommand command, MessageHeaders headers) {
        log.info("Approving standard order for customer {}", command.customerId());
        return new BasicOrderResponse(header(headers, "correlationId"), "standard", true,
                "Standard order was approved");
    }

    /**
     * Формирует ответ для заказов, которые не прошли filter.
     *
     * @param command внутренняя команда заказа
     * @param headers заголовки сообщения
     * @return отрицательный ответ без выброса исключения
     */
    public BasicOrderResponse reject(BasicOrderCommand command, MessageHeaders headers) {
        log.info("Rejecting order for customer {}", command.customerId());
        return new BasicOrderResponse(header(headers, "correlationId"), "rejected", false,
                "Order was rejected by validation filter");
    }

    private String header(MessageHeaders headers, String name) {
        Object value = headers.get(name);
        return value == null ? "n/a" : value.toString();
    }
}
