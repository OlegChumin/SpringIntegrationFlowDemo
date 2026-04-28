package org.example.springintegrationflowdemo.demobasic.flow;

import org.example.springintegrationflowdemo.demobasic.api.BasicOrderRequest;
import org.example.springintegrationflowdemo.demobasic.api.BasicOrderResponse;
import org.springframework.integration.annotation.Gateway;
import org.springframework.integration.annotation.MessagingGateway;

/**
 * Типобезопасный вход в messaging-flow.
 * <p>
 * Для разработчика, привыкшего к обычным Spring-сервисам, {@code MessagingGateway}
 * часто является самым удобным способом начать работать со Spring Integration.
 * Снаружи кажется, что вызывается обычный Java-метод, а внутри создается
 * сообщение и отправляется в канал.
 */
@MessagingGateway(defaultRequestChannel = "basicOrderInputChannel", errorChannel = "basicOrderErrorChannel")
public interface BasicOrderGateway {

    /**
     * Отправляет заказ во внутренний учебный flow.
     *
     * @param request входные данные заказа
     * @return результат маршрутизации и обработки
     */
    @Gateway
    BasicOrderResponse process(BasicOrderRequest request);
}
