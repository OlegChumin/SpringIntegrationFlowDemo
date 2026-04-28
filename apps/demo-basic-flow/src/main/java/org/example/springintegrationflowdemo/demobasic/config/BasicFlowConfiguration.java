package org.example.springintegrationflowdemo.demobasic.config;

import java.util.UUID;

import org.example.springintegrationflowdemo.demobasic.flow.BasicOrderCommand;
import org.example.springintegrationflowdemo.demobasic.service.BasicOrderErrorService;
import org.example.springintegrationflowdemo.demobasic.service.BasicOrderRoutingService;
import org.example.springintegrationflowdemo.demobasic.service.BasicOrderService;
import org.example.springintegrationflowdemo.demobasic.service.BasicOrderTransformer;
import org.example.springintegrationflowdemo.demobasic.service.BasicOrderValidationService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.integration.dsl.IntegrationFlow;
import org.springframework.messaging.MessageChannel;

/**
 * Собирает базовый демонстрационный flow из простых EIP-компонентов.
 */
@Configuration
public class BasicFlowConfiguration {

    /**
     * Основной входной канал для gateway.
     *
     * @return direct-channel для синхронного request-reply сценария
     */
    @Bean
    public MessageChannel basicOrderInputChannel() {
        return new DirectChannel();
    }

    /**
     * Отдельный канал после этапа enrich/transform, чтобы явно показать
     * наличие промежуточных каналов в пайплайне.
     *
     * @return direct-channel для продолжения обработки
     */
    @Bean
    public MessageChannel basicOrderValidationChannel() {
        return new DirectChannel();
    }

    /**
     * Канал для обработки ошибок request-reply сценария.
     *
     * @return direct-channel для ошибок
     */
    @Bean
    public MessageChannel basicOrderErrorChannel() {
        return new DirectChannel();
    }

    /**
     * Основной учебный flow.
     *
     * @param transformer сервис преобразования DTO в команду
     * @param validationService сервис учебной валидации
     * @param routingService сервис вычисления ветки маршрута
     * @param orderService бизнес-обработчик веток
     * @return собранный integration flow
     */
    @Bean
    public IntegrationFlow basicOrderFlow(
            BasicOrderTransformer transformer,
            BasicOrderValidationService validationService,
            BasicOrderRoutingService routingService,
            BasicOrderService orderService
    ) {
        return IntegrationFlow.from("basicOrderInputChannel")
                .enrichHeaders(headers -> headers.headerFunction("correlationId", message -> UUID.randomUUID().toString()))
                .channel("basicOrderValidationChannel")
                .transform(transformer, "transform")
                .filter(BasicOrderCommand.class, validationService::isAllowed,
                        endpoint -> endpoint.discardFlow(flow -> flow.handle(orderService, "reject")))
                .route(BasicOrderCommand.class, routingService::route, mapping -> mapping
                        .subFlowMapping("express", flow -> flow.handle(orderService, "approveExpress"))
                        .subFlowMapping("standard", flow -> flow.handle(orderService, "approveStandard")))
                .get();
    }

    /**
     * Выделенный error flow, который превращает исключение в учебный ответ.
     *
     * @param errorService сервис нормализации ошибки
     * @return flow обработки ошибок
     */
    @Bean
    public IntegrationFlow basicOrderErrorFlow(BasicOrderErrorService errorService) {
        return IntegrationFlow.from("basicOrderErrorChannel")
                .handle(errorService, "build")
                .get();
    }
}
