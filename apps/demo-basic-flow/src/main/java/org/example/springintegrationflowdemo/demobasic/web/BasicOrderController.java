package org.example.springintegrationflowdemo.demobasic.web;

import org.example.springintegrationflowdemo.demobasic.api.BasicOrderRequest;
import org.example.springintegrationflowdemo.demobasic.api.BasicOrderResponse;
import org.example.springintegrationflowdemo.demobasic.flow.BasicOrderGateway;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * HTTP-обертка над локальным flow.
 * <p>
 * Контроллер здесь нужен только как удобная точка запуска для ручного
 * тестирования. Главная учебная ценность остается внутри Integration Flow.
 */
@RestController
@RequestMapping("/demo/basic")
public class BasicOrderController {

    private final BasicOrderGateway gateway;

    /**
     * Создает контроллер.
     *
     * @param gateway типобезопасный вход в messaging-flow
     */
    public BasicOrderController(BasicOrderGateway gateway) {
        this.gateway = gateway;
    }

    /**
     * Принимает HTTP-запрос и передает его во внутренний Spring Integration flow.
     *
     * @param request входные данные заказа
     * @return результат обработки
     */
    @PostMapping("/orders")
    public BasicOrderResponse submit(@RequestBody BasicOrderRequest request) {
        return gateway.process(request);
    }
}
