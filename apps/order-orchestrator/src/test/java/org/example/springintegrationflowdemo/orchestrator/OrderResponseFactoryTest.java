package org.example.springintegrationflowdemo.orchestrator;

import java.math.BigDecimal;
import java.util.List;

import org.example.springintegrationflowdemo.contracts.CreateOrderRequest;
import org.example.springintegrationflowdemo.contracts.InventoryReleaseResponse;
import org.example.springintegrationflowdemo.contracts.InventoryReservationResponse;
import org.example.springintegrationflowdemo.contracts.OrderItemRequest;
import org.example.springintegrationflowdemo.contracts.OrderPriority;
import org.example.springintegrationflowdemo.contracts.OrderStatus;
import org.example.springintegrationflowdemo.contracts.PaymentChargeResponse;
import org.example.springintegrationflowdemo.contracts.PaymentChargeStatus;
import org.example.springintegrationflowdemo.contracts.ShipmentResponse;
import org.example.springintegrationflowdemo.orchestrator.model.OrderProcessContext;
import org.example.springintegrationflowdemo.orchestrator.service.OrderResponseFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Проверяет построение итогового ответа orchestrator.
 */
@DisplayName("order-orchestrator: построение финального ответа")
class OrderResponseFactoryTest {

    private final OrderResponseFactory factory = new OrderResponseFactory();

    @Test
    @DisplayName("должен построить completed response")
    void shouldBuildCompletedResponse() {
        OrderProcessContext context = OrderProcessContext.initial(
                        "ord-1",
                        "corr-1",
                        new CreateOrderRequest(
                                "customer-1",
                                List.of(new OrderItemRequest("BOOK-1", 1)),
                                BigDecimal.valueOf(100),
                                "OK-1",
                                "Main Street 1",
                                OrderPriority.STANDARD
                        ))
                .withReservations(List.of(new InventoryReservationResponse("ord-1", "BOOK-1", 1, true, "res-1", "W1", "Reserved")))
                .withChargeResponse(new PaymentChargeResponse("ord-1", PaymentChargeStatus.CHARGED, "txn-1", "Charged"))
                .withShipmentResponse(new ShipmentResponse("ord-1", "shp-1", "DHL", "CREATED", "Created"));

        var response = factory.completed(context);

        assertThat(response.status()).isEqualTo(OrderStatus.COMPLETED);
        assertThat(response.chargeResponse().transactionId()).isEqualTo("txn-1");
        assertThat(response.releaseResponse()).isNull();
    }

    @Test
    @DisplayName("должен построить compensated response")
    void shouldBuildCompensatedResponse() {
        OrderProcessContext context = OrderProcessContext.initial(
                        "ord-2",
                        "corr-2",
                        new CreateOrderRequest(
                                "customer-2",
                                List.of(new OrderItemRequest("BOOK-1", 1)),
                                BigDecimal.valueOf(100),
                                "OK-2",
                                "FAIL_SHIP street",
                                OrderPriority.EXPRESS
                        ))
                .withReservations(List.of(new InventoryReservationResponse("ord-2", "BOOK-1", 1, true, "res-2", "W1", "Reserved")))
                .withChargeResponse(new PaymentChargeResponse("ord-2", PaymentChargeStatus.CHARGED, "txn-2", "Charged"))
                .withReleaseResponse(new InventoryReleaseResponse("ord-2", 1, true, "Released"))
                .withFailureReason("Shipment failed");

        var response = factory.compensated(context);

        assertThat(response.status()).isEqualTo(OrderStatus.COMPENSATED);
        assertThat(response.releaseResponse().released()).isTrue();
        assertThat(response.message()).contains("Shipment failed");
    }
}
