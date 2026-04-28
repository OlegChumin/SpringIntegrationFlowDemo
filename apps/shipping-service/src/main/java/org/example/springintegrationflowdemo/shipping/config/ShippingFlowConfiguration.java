package org.example.springintegrationflowdemo.shipping.config;

import org.example.springintegrationflowdemo.contracts.ShipmentRequest;
import org.example.springintegrationflowdemo.shipping.service.ShippingProcessingService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.integration.dsl.IntegrationFlow;
import org.springframework.integration.http.dsl.Http;

/**
 * Собирает HTTP inbound flow shipping-service.
 */
@Configuration
public class ShippingFlowConfiguration {

    /**
     * Flow создания отправления.
     *
     * @param shippingProcessingService сервис создания отправления
     * @return integration flow
     */
    @Bean
    public IntegrationFlow shipmentFlow(ShippingProcessingService shippingProcessingService) {
        return IntegrationFlow.from(Http.inboundGateway("/api/shipments")
                        .requestMapping(mapping -> mapping.methods(HttpMethod.POST))
                        .requestPayloadType(ShipmentRequest.class))
                .handle(shippingProcessingService, "createShipment")
                .get();
    }
}
