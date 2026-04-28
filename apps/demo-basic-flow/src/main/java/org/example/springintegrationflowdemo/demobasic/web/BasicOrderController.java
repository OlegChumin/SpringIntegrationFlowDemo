package org.example.springintegrationflowdemo.demobasic.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Demo Basic Flow", description = "Базовые endpoint-ы для изучения gateway, transformer, filter, router и errorChannel")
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
    @Operation(
            summary = "Запустить базовый flow обработки заказа",
            description = "Создает message, enrich-ит его correlation metadata, прогоняет через transformer, filter и router и возвращает итоговый ответ."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Flow завершен и вернул результат",
                    content = @Content(schema = @Schema(implementation = BasicOrderResponse.class)))
    })
    public BasicOrderResponse submit(@RequestBody BasicOrderRequest request) {
        return gateway.process(request);
    }
}
