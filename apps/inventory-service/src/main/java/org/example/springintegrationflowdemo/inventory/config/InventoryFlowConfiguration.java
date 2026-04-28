package org.example.springintegrationflowdemo.inventory.config;

import org.example.springintegrationflowdemo.contracts.InventoryReleaseRequest;
import org.example.springintegrationflowdemo.contracts.InventoryReservationRequest;
import org.example.springintegrationflowdemo.inventory.service.InventoryManagementService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.integration.dsl.IntegrationFlow;
import org.springframework.integration.http.dsl.Http;

/**
 * Собирает HTTP inbound flows inventory-service.
 */
@Configuration
public class InventoryFlowConfiguration {

    /**
     * HTTP flow для резервирования товара.
     *
     * @param inventoryManagementService сервис резервирования
     * @return integration flow
     */
    @Bean
    public IntegrationFlow reservationFlow(InventoryManagementService inventoryManagementService) {
        return IntegrationFlow.from(Http.inboundGateway("/api/inventory/reservations")
                        .requestMapping(mapping -> mapping.methods(HttpMethod.POST))
                        .requestPayloadType(InventoryReservationRequest.class))
                .handle(inventoryManagementService, "reserve")
                .get();
    }

    /**
     * HTTP flow для компенсационного release.
     *
     * @param inventoryManagementService сервис снятия резервов
     * @return integration flow
     */
    @Bean
    public IntegrationFlow releaseFlow(InventoryManagementService inventoryManagementService) {
        return IntegrationFlow.from(Http.inboundGateway("/api/inventory/releases")
                        .requestMapping(mapping -> mapping.methods(HttpMethod.POST))
                        .requestPayloadType(InventoryReleaseRequest.class))
                .handle(inventoryManagementService, "release")
                .get();
    }
}
