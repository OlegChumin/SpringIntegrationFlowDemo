package org.example.springintegrationflowdemo.shipping.service;

import java.util.UUID;

import org.example.springintegrationflowdemo.contracts.ShipmentRequest;
import org.example.springintegrationflowdemo.contracts.ShipmentResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Учебная логика shipping-service.
 */
@Service
public class ShippingProcessingService {

    private static final Logger log = LoggerFactory.getLogger(ShippingProcessingService.class);

    /**
     * Пытается создать отправление.
     *
     * @param request запрос на создание отправления
     * @return результат работы shipping-service
     */
    public ShipmentResponse createShipment(ShipmentRequest request) {
        log.info("Creating shipment for order {}", request.orderId());

        if (request.shippingAddress() != null && request.shippingAddress().contains("FAIL_SHIP")) {
            return new ShipmentResponse(request.orderId(), null, "DHL", "FAILED", "Shipping provider rejected the address");
        }

        return new ShipmentResponse(request.orderId(), "shp-" + UUID.randomUUID(), "DHL", "CREATED", "Shipment created");
    }
}
