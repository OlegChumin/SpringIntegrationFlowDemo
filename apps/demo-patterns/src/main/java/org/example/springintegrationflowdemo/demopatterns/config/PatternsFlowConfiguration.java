package org.example.springintegrationflowdemo.demopatterns.config;

import java.util.UUID;

import org.example.springintegrationflowdemo.demopatterns.service.ProductCatalogService;
import org.example.springintegrationflowdemo.demopatterns.service.QuoteAggregationService;
import org.example.springintegrationflowdemo.demopatterns.service.QuoteAuditTrailService;
import org.example.springintegrationflowdemo.demopatterns.service.QuoteErrorService;
import org.example.springintegrationflowdemo.demopatterns.service.QuotePricingService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.integration.dsl.IntegrationFlow;
import org.springframework.integration.http.dsl.Http;
import org.springframework.messaging.MessageChannel;

/**
 * Конфигурация flow с более продвинутыми message-based patterns.
 */
@Configuration
public class PatternsFlowConfiguration {

    /**
     * Отдельный канал после publish-subscribe ветвления.
     *
     * @return direct-channel для основной расчетной цепочки
     */
    @Bean
    public MessageChannel quoteProcessingChannel() {
        return new DirectChannel();
    }

    /**
     * Канал для wire tap сообщений.
     *
     * @return direct-channel для аудита
     */
    @Bean
    public MessageChannel quoteTapChannel() {
        return new DirectChannel();
    }

    /**
     * Канал для обработки ошибок HTTP inbound gateway.
     *
     * @return direct-channel для error flow
     */
    @Bean
    public MessageChannel quoteErrorChannel() {
        return new DirectChannel();
    }

    /**
     * Основной HTTP flow, который показывает splitter, enrichment,
     * pricing и aggregator.
     *
     * @param auditTrailService сервис аудита
     * @param catalogService сервис lookup и enrichment
     * @param pricingService сервис расчета стоимости
     * @param aggregationService сервис сборки финального ответа
     * @return собранный integration flow
     */
    @Bean
    public IntegrationFlow quoteHttpFlow(
            QuoteAuditTrailService auditTrailService,
            ProductCatalogService catalogService,
            QuotePricingService pricingService,
            QuoteAggregationService aggregationService
    ) {
        return IntegrationFlow
                .from(Http.inboundGateway("/demo/patterns/quotes")
                        .requestMapping(mapping -> mapping.methods(HttpMethod.POST))
                        .requestPayloadType(org.example.springintegrationflowdemo.demopatterns.api.QuoteRequest.class)
                        .errorChannel("quoteErrorChannel"))
                .enrichHeaders(headers -> headers
                        .headerFunction("flowCorrelationId", message -> UUID.randomUUID().toString())
                        .headerExpression("customerId", "payload.customerId")
                        .headerExpression("loyaltyLevel", "payload.loyaltyLevel"))
                .wireTap("quoteTapChannel")
                .publishSubscribeChannel(publishSubscribe -> publishSubscribe
                        .subscribe(flow -> flow.handle(auditTrailService, "recordReceipt"))
                        .subscribe(flow -> flow.channel("quoteProcessingChannel")))
                .channel("quoteProcessingChannel")
                .split("payload.items")
                .handle(catalogService, "enrich")
                .handle(pricingService, "price")
                .aggregate(aggregator -> aggregator.outputProcessor(aggregationService::build))
                .get();
    }

    /**
     * Отдельный tap flow, который получает копии сообщений и пишет аудит.
     *
     * @param auditTrailService сервис аудита
     * @return flow wire tap
     */
    @Bean
    public IntegrationFlow quoteTapFlow(QuoteAuditTrailService auditTrailService) {
        return IntegrationFlow.from("quoteTapChannel")
                .handle(auditTrailService, "recordTap")
                .get();
    }

    /**
     * Error flow для HTTP request-reply сценария.
     *
     * @param errorService сервис нормализации ошибок
     * @return flow обработки ошибок
     */
    @Bean
    public IntegrationFlow quoteErrorFlow(QuoteErrorService errorService) {
        return IntegrationFlow.from("quoteErrorChannel")
                .handle(errorService, "toResponse")
                .get();
    }
}
