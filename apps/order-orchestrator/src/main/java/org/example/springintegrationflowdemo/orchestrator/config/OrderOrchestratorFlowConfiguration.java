package org.example.springintegrationflowdemo.orchestrator.config;

import org.example.springintegrationflowdemo.contracts.CreateOrderRequest;
import org.example.springintegrationflowdemo.contracts.InventoryReleaseResponse;
import org.example.springintegrationflowdemo.contracts.InventoryReservationResponse;
import org.example.springintegrationflowdemo.contracts.PaymentChargeResponse;
import org.example.springintegrationflowdemo.contracts.PaymentRefundResponse;
import org.example.springintegrationflowdemo.contracts.ShipmentResponse;
import org.example.springintegrationflowdemo.orchestrator.model.OrderProcessContext;
import org.example.springintegrationflowdemo.orchestrator.service.CompensationFlowService;
import org.example.springintegrationflowdemo.orchestrator.service.NotificationEventFactory;
import org.example.springintegrationflowdemo.orchestrator.service.OrderAuditService;
import org.example.springintegrationflowdemo.orchestrator.service.OrderContextFactory;
import org.example.springintegrationflowdemo.orchestrator.service.OrderDecisionService;
import org.example.springintegrationflowdemo.orchestrator.service.OrderResponseFactory;
import org.example.springintegrationflowdemo.orchestrator.service.OrderValidationService;
import org.example.springintegrationflowdemo.orchestrator.service.OrchestratorErrorService;
import org.example.springintegrationflowdemo.orchestrator.service.PaymentFlowService;
import org.example.springintegrationflowdemo.orchestrator.service.ReservationAggregationService;
import org.example.springintegrationflowdemo.orchestrator.service.ShipmentFlowService;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.integration.dsl.IntegrationFlow;
import org.springframework.integration.dsl.StandardIntegrationFlow;
import org.springframework.integration.http.dsl.Http;
import org.springframework.integration.amqp.dsl.Amqp;
import org.springframework.messaging.MessageChannel;

/**
 * Собирает основной orchestrator flow.
 */
@Configuration
public class OrderOrchestratorFlowConfiguration {

    private final String inventoryBaseUrl;
    private final String paymentBaseUrl;
    private final String shippingBaseUrl;

    /**
     * Создает конфигурацию и принимает внешние адреса зависимых сервисов.
     *
     * @param inventoryBaseUrl base URL inventory-service
     * @param paymentBaseUrl base URL payment-service
     * @param shippingBaseUrl base URL shipping-service
     */
    public OrderOrchestratorFlowConfiguration(
            @Value("${app.services.inventory-base-url}") String inventoryBaseUrl,
            @Value("${app.services.payment-base-url}") String paymentBaseUrl,
            @Value("${app.services.shipping-base-url}") String shippingBaseUrl
    ) {
        this.inventoryBaseUrl = inventoryBaseUrl;
        this.paymentBaseUrl = paymentBaseUrl;
        this.shippingBaseUrl = shippingBaseUrl;
    }

    /**
     * Канал для аудита входящих заказов.
     *
     * @return direct-channel аудита
     */
    @Bean
    public MessageChannel orderAuditChannel() {
        return new DirectChannel();
    }

    /**
     * Канал для нормализованной обработки ошибок orchestrator flow.
     *
     * @return error channel
     */
    @Bean
    public MessageChannel orderErrorChannel() {
        return new DirectChannel();
    }

    /**
     * Канал для событий успешных заказов.
     *
     * @return channel с копиями успешных payload
     */
    @Bean
    public MessageChannel completedOrderNotificationChannel() {
        return new DirectChannel();
    }

    /**
     * Канал для событий отклоненных заказов.
     *
     * @return channel с копиями payload
     */
    @Bean
    public MessageChannel rejectedOrderNotificationChannel() {
        return new DirectChannel();
    }

    /**
     * Канал для событий компенсированных заказов.
     *
     * @return channel с копиями payload
     */
    @Bean
    public MessageChannel compensatedOrderNotificationChannel() {
        return new DirectChannel();
    }

    /**
     * Канал для подготовки AMQP-отправки.
     *
     * @return канал событий уведомлений
     */
    @Bean
    public MessageChannel notificationEventsChannel() {
        return new DirectChannel();
    }

    /**
     * Основной inbound flow оркестратора.
     *
     * @return главный integration flow
     */
    @Bean
    public IntegrationFlow orderOrchestratorFlow(
            OrderContextFactory contextFactory,
            OrderAuditService auditService,
            OrderValidationService validationService,
            ReservationAggregationService aggregationService,
            OrderDecisionService decisionService,
            PaymentFlowService paymentFlowService,
            ShipmentFlowService shipmentFlowService,
            CompensationFlowService compensationFlowService,
            OrderResponseFactory responseFactory
    ) {
        return IntegrationFlow
                .from(Http.inboundGateway("/orders")
                        .requestMapping(mapping -> mapping.methods(HttpMethod.POST))
                        .requestPayloadType(CreateOrderRequest.class)
                        .errorChannel("orderErrorChannel"))
                .transform(contextFactory, "create")
                .wireTap("orderAuditChannel")
                .handle(validationService, "validate")
                .enrichHeaders(headers -> headers
                        .headerExpression("correlationId", "payload.correlationId")
                        .headerExpression("orderId", "payload.orderId")
                        .headerFunction("orderContext", message -> message.getPayload()))
                .split(OrderProcessContext.class, OrderProcessContext::toReservationRequests)
                .handle(Http.outboundGateway(inventoryBaseUrl + "/api/inventory/reservations")
                        .httpMethod(HttpMethod.POST)
                        .expectedResponseType(InventoryReservationResponse.class))
                .aggregate(aggregator -> aggregator.outputProcessor(aggregationService::merge))
                .route(OrderProcessContext.class, decisionService::afterReservations, mapping -> mapping
                        .subFlowMapping("payment", paymentSubFlow(
                                decisionService,
                                paymentFlowService,
                                shipmentFlowService,
                                compensationFlowService,
                                responseFactory))
                        .subFlowMapping("inventoryRejected", flow -> flow
                                .transform(OrderProcessContext.class,
                                        context -> context.withFailureReason("Inventory reservation failed: " + context.reservationSummary()))
                                .wireTap("rejectedOrderNotificationChannel")
                                .transform(responseFactory, "rejected")))
                .get();
    }

    /**
     * Flow аудита входящего заказа.
     *
     * @param auditService сервис аудита
     * @return отдельный audit flow
     */
    @Bean
    public IntegrationFlow orderAuditFlow(OrderAuditService auditService) {
        return IntegrationFlow.from("orderAuditChannel")
                .handle(auditService, "logReceived")
                .get();
    }

    /**
     * Flow обработки ошибок orchestrator.
     *
     * @param errorService сервис нормализации ошибок
     * @return error flow
     */
    @Bean
    public IntegrationFlow orderErrorFlow(OrchestratorErrorService errorService) {
        return IntegrationFlow.from("orderErrorChannel")
                .handle(errorService, "toResponse")
                .get();
    }

    /**
     * Flow формирования и отправки уведомления об успешном заказе.
     *
     * @param eventFactory фабрика событий уведомления
     * @return flow для completed-заказов
     */
    @Bean
    public IntegrationFlow completedOrderNotificationFlow(NotificationEventFactory eventFactory) {
        return IntegrationFlow.from("completedOrderNotificationChannel")
                .transform(eventFactory, "completed")
                .channel("notificationEventsChannel")
                .get();
    }

    /**
     * Flow формирования и отправки уведомления об отклоненном заказе.
     *
     * @param eventFactory фабрика событий уведомления
     * @return flow для rejected-заказов
     */
    @Bean
    public IntegrationFlow rejectedOrderNotificationFlow(NotificationEventFactory eventFactory) {
        return IntegrationFlow.from("rejectedOrderNotificationChannel")
                .transform(eventFactory, "rejected")
                .channel("notificationEventsChannel")
                .get();
    }

    /**
     * Flow формирования и отправки уведомления о компенсированном заказе.
     *
     * @param eventFactory фабрика событий уведомления
     * @return flow для compensated-заказов
     */
    @Bean
    public IntegrationFlow compensatedOrderNotificationFlow(NotificationEventFactory eventFactory) {
        return IntegrationFlow.from("compensatedOrderNotificationChannel")
                .transform(eventFactory, "compensated")
                .channel("notificationEventsChannel")
                .get();
    }

    /**
     * AMQP outbound flow для публикации событий в RabbitMQ.
     *
     * @param rabbitTemplate rabbit template
     * @return flow отправки в exchange
     */
    @Bean
    public IntegrationFlow notificationOutboundFlow(RabbitTemplate rabbitTemplate) {
        return IntegrationFlow.from("notificationEventsChannel")
                .handle(Amqp.outboundAdapter(rabbitTemplate)
                        .exchangeName(org.example.springintegrationflowdemo.contracts.MessagingTopology.ORDER_EVENTS_EXCHANGE)
                        .routingKey(org.example.springintegrationflowdemo.contracts.MessagingTopology.ORDER_NOTIFICATIONS_ROUTING_KEY))
                .get();
    }

    private StandardIntegrationFlow paymentSubFlow(
            OrderDecisionService decisionService,
            PaymentFlowService paymentFlowService,
            ShipmentFlowService shipmentFlowService,
            CompensationFlowService compensationFlowService,
            OrderResponseFactory responseFactory
    ) {
        return IntegrationFlow.fromSupplier(() -> null)
                .gateway(flow -> flow
                        .enrichHeaders(headers -> headers.headerFunction("orderContext", message -> message.getPayload()))
                        .transform(paymentFlowService, "toChargeRequest")
                        .handle(Http.outboundGateway(paymentBaseUrl + "/api/payments/charges")
                                .httpMethod(HttpMethod.POST)
                                .expectedResponseType(PaymentChargeResponse.class))
                        .transform(paymentFlowService, "attachChargeResponse")
                        .route(OrderProcessContext.class, decisionService::afterPayment, mapping -> mapping
                                .subFlowMapping("shipping", shippingSubFlow(
                                        decisionService,
                                        shipmentFlowService,
                                        compensationFlowService,
                                        responseFactory))
                                .subFlowMapping("paymentCompensation", flow2 -> flow2
                                        .enrichHeaders(headers -> headers.headerFunction("orderContext", message -> message.getPayload()))
                                        .transform(compensationFlowService, "toReleaseRequest")
                                        .handle(Http.outboundGateway(inventoryBaseUrl + "/api/inventory/releases")
                                                .httpMethod(HttpMethod.POST)
                                                .expectedResponseType(InventoryReleaseResponse.class))
                                        .transform(compensationFlowService, "attachReleaseResponse")
                                        .wireTap("compensatedOrderNotificationChannel")
                                        .transform(responseFactory, "compensated"))))
                .get();
    }

    private StandardIntegrationFlow shippingSubFlow(
            OrderDecisionService decisionService,
            ShipmentFlowService shipmentFlowService,
            CompensationFlowService compensationFlowService,
            OrderResponseFactory responseFactory
    ) {
        return IntegrationFlow.fromSupplier(() -> null)
                .gateway(flow -> flow
                        .enrichHeaders(headers -> headers.headerFunction("orderContext", message -> message.getPayload()))
                        .transform(shipmentFlowService, "toShipmentRequest")
                        .handle(Http.outboundGateway(shippingBaseUrl + "/api/shipments")
                                .httpMethod(HttpMethod.POST)
                                .expectedResponseType(ShipmentResponse.class))
                        .transform(shipmentFlowService, "attachShipmentResponse")
                        .route(OrderProcessContext.class, decisionService::afterShipment, mapping -> mapping
                                .subFlowMapping("success", flow2 -> flow2
                                        .wireTap("completedOrderNotificationChannel")
                                        .transform(responseFactory, "completed"))
                                .subFlowMapping("shippingCompensation", flow2 -> flow2
                                        .enrichHeaders(headers -> headers.headerFunction("orderContext", message -> message.getPayload()))
                                        .transform(compensationFlowService, "toRefundRequest")
                                        .handle(Http.outboundGateway(paymentBaseUrl + "/api/payments/refunds")
                                                .httpMethod(HttpMethod.POST)
                                                .expectedResponseType(PaymentRefundResponse.class))
                                        .transform(compensationFlowService, "attachRefundResponse")
                                        .enrichHeaders(headers -> headers.headerFunction("orderContext", message -> message.getPayload()))
                                        .transform(compensationFlowService, "toReleaseRequest")
                                        .handle(Http.outboundGateway(inventoryBaseUrl + "/api/inventory/releases")
                                                .httpMethod(HttpMethod.POST)
                                                .expectedResponseType(InventoryReleaseResponse.class))
                                        .transform(compensationFlowService, "attachReleaseResponse")
                                        .wireTap("compensatedOrderNotificationChannel")
                                        .transform(responseFactory, "compensated"))))
                .get();
    }
}
