package org.example.springintegrationflowdemo.demobasic;

import java.math.BigDecimal;

import org.example.springintegrationflowdemo.contracts.OrderPriority;
import org.example.springintegrationflowdemo.demobasic.api.BasicOrderRequest;
import org.example.springintegrationflowdemo.demobasic.api.BasicOrderResponse;
import org.example.springintegrationflowdemo.demobasic.flow.BasicOrderGateway;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Проверяет базовый локальный flow.
 */
@DisplayName("demo-basic-flow: базовый integration flow")
@SpringBootTest
class BasicOrderFlowTest {

    @Autowired
    private BasicOrderGateway gateway;

    @Test
    @DisplayName("должен провести срочный заказ через express route")
    void shouldApproveExpressOrder() {
        BasicOrderResponse response = gateway.process(new BasicOrderRequest(
                "customer-1",
                BigDecimal.valueOf(1200),
                OrderPriority.EXPRESS,
                false
        ));

        assertThat(response.approved()).isTrue();
        assertThat(response.route()).isEqualTo("express");
        assertThat(response.correlationId()).isNotBlank();
    }

    @Test
    @DisplayName("должен отклонить заказ, если filter не пропускает сообщение")
    void shouldRejectOrderWhenValidationFails() {
        BasicOrderResponse response = gateway.process(new BasicOrderRequest(
                "customer-2",
                BigDecimal.valueOf(20_000),
                OrderPriority.STANDARD,
                false
        ));

        assertThat(response.approved()).isFalse();
        assertThat(response.route()).isEqualTo("rejected");
        assertThat(response.message()).contains("validation filter");
    }

    @Test
    @DisplayName("должен вернуть нормализованный ответ через errorChannel при исключении")
    void shouldHandleExceptionViaErrorChannel() {
        BasicOrderResponse response = gateway.process(new BasicOrderRequest(
                "explode",
                BigDecimal.valueOf(500),
                OrderPriority.STANDARD,
                true
        ));

        assertThat(response.approved()).isFalse();
        assertThat(response.route()).isEqualTo("error");
        assertThat(response.message()).contains("Technical error");
    }
}
