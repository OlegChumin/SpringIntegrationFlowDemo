package org.example.springintegrationflowdemo.payment.config;

import org.example.springintegrationflowdemo.contracts.PaymentChargeRequest;
import org.example.springintegrationflowdemo.contracts.PaymentRefundRequest;
import org.example.springintegrationflowdemo.payment.service.PaymentProcessingService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.integration.dsl.IntegrationFlow;
import org.springframework.integration.http.dsl.Http;

/**
 * Собирает HTTP inbound flows payment-service.
 */
@Configuration
public class PaymentFlowConfiguration {

    /**
     * Flow для charge-запросов.
     *
     * @param paymentProcessingService платежный сервис
     * @return integration flow
     */
    @Bean
    public IntegrationFlow chargeFlow(PaymentProcessingService paymentProcessingService) {
        return IntegrationFlow.from(Http.inboundGateway("/api/payments/charges")
                        .requestMapping(mapping -> mapping.methods(HttpMethod.POST))
                        .requestPayloadType(PaymentChargeRequest.class))
                .handle(paymentProcessingService, "charge")
                .get();
    }

    /**
     * Flow для refund-запросов.
     *
     * @param paymentProcessingService платежный сервис
     * @return integration flow
     */
    @Bean
    public IntegrationFlow refundFlow(PaymentProcessingService paymentProcessingService) {
        return IntegrationFlow.from(Http.inboundGateway("/api/payments/refunds")
                        .requestMapping(mapping -> mapping.methods(HttpMethod.POST))
                        .requestPayloadType(PaymentRefundRequest.class))
                .handle(paymentProcessingService, "refund")
                .get();
    }
}
