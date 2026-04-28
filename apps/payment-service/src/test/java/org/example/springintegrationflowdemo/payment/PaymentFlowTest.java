package org.example.springintegrationflowdemo.payment;

import java.math.BigDecimal;

import org.example.springintegrationflowdemo.contracts.PaymentChargeRequest;
import org.example.springintegrationflowdemo.contracts.PaymentChargeResponse;
import org.example.springintegrationflowdemo.contracts.PaymentChargeStatus;
import org.example.springintegrationflowdemo.contracts.PaymentRefundRequest;
import org.example.springintegrationflowdemo.contracts.PaymentRefundResponse;
import org.example.springintegrationflowdemo.contracts.PaymentRefundStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Проверяет charge/refund сценарии payment-service.
 */
@DisplayName("payment-service: charge и refund")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class PaymentFlowTest {

    @LocalServerPort
    private int port;

    @Test
    @DisplayName("должен успешно списать и вернуть средства")
    void shouldChargeAndRefundPayment() {
        PaymentChargeResponse chargeResponse = client().post()
                .uri("/api/payments/charges")
                .body(new PaymentChargeRequest("ord-1", "customer-1", BigDecimal.valueOf(250), "OK-1"))
                .retrieve()
                .body(PaymentChargeResponse.class);

        assertThat(chargeResponse).isNotNull();
        assertThat(chargeResponse.status()).isEqualTo(PaymentChargeStatus.CHARGED);

        PaymentRefundResponse refundResponse = client().post()
                .uri("/api/payments/refunds")
                .body(new PaymentRefundRequest("ord-1", chargeResponse.transactionId(), BigDecimal.valueOf(250), "test"))
                .retrieve()
                .body(PaymentRefundResponse.class);

        assertThat(refundResponse).isNotNull();
        assertThat(refundResponse.status()).isEqualTo(PaymentRefundStatus.REFUNDED);
    }

    private RestClient client() {
        return RestClient.builder()
                .baseUrl("http://localhost:" + port)
                .build();
    }
}
