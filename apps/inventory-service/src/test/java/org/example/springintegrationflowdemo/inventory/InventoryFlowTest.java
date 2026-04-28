package org.example.springintegrationflowdemo.inventory;

import org.example.springintegrationflowdemo.contracts.InventoryReleaseRequest;
import org.example.springintegrationflowdemo.contracts.InventoryReleaseResponse;
import org.example.springintegrationflowdemo.contracts.InventoryReservationRequest;
import org.example.springintegrationflowdemo.contracts.InventoryReservationResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.web.client.RestClient;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Проверяет ключевые сценарии inventory-service.
 */
@DisplayName("inventory-service: резервирование и release")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class InventoryFlowTest {

    @LocalServerPort
    private int port;

    @Test
    @DisplayName("должен зарезервировать и потом освободить товар")
    void shouldReserveAndReleaseStock() {
        InventoryReservationResponse reserveResponse = client().post()
                .uri("/api/inventory/reservations")
                .body(new InventoryReservationRequest("ord-1", "BOOK-1", 1))
                .retrieve()
                .body(InventoryReservationResponse.class);

        assertThat(reserveResponse).isNotNull();
        assertThat(reserveResponse.reserved()).isTrue();

        InventoryReleaseResponse releaseResponse = client().post()
                .uri("/api/inventory/releases")
                .body(new InventoryReleaseRequest("ord-1", List.of(reserveResponse.reservationId()), "test"))
                .retrieve()
                .body(InventoryReleaseResponse.class);

        assertThat(releaseResponse).isNotNull();
        assertThat(releaseResponse.releasedCount()).isEqualTo(1);
    }

    private RestClient client() {
        return RestClient.builder()
                .baseUrl("http://localhost:" + port)
                .build();
    }
}
