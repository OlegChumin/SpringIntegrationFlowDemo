package org.example.springintegrationflowdemo.shipping;

import java.util.List;

import org.example.springintegrationflowdemo.contracts.OrderPriority;
import org.example.springintegrationflowdemo.contracts.ShipmentItem;
import org.example.springintegrationflowdemo.contracts.ShipmentRequest;
import org.example.springintegrationflowdemo.contracts.ShipmentResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Проверяет happy path shipping-service.
 */
@DisplayName("shipping-service: создание отправления")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ShippingFlowTest {

    @LocalServerPort
    private int port;

    @Test
    @DisplayName("должен создать shipment для корректного адреса")
    void shouldCreateShipment() {
        ShipmentResponse response = client().post()
                .uri("/api/shipments")
                .body(new ShipmentRequest(
                        "ord-1",
                        "customer-1",
                        "Main Street 1",
                        List.of(new ShipmentItem("BOOK-1", 1)),
                        OrderPriority.STANDARD
                ))
                .retrieve()
                .body(ShipmentResponse.class);

        assertThat(response).isNotNull();
        assertThat(response.status()).isEqualTo("CREATED");
        assertThat(response.shipmentId()).isNotBlank();
    }

    private RestClient client() {
        return RestClient.builder()
                .baseUrl("http://localhost:" + port)
                .build();
    }
}
