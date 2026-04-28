package org.example.springintegrationflowdemo.demobasic.api;

import java.math.BigDecimal;

import io.swagger.v3.oas.annotations.media.Schema;
import org.example.springintegrationflowdemo.contracts.OrderPriority;

/**
 * Входная модель для локального демонстрационного flow.
 *
 * @param customerId идентификатор клиента
 * @param totalAmount сумма заказа
 * @param priority приоритет заказа
 * @param trustedCustomer признак доверенного клиента
 */
@Schema(description = "Учебный запрос для базового Spring Integration flow")
public record BasicOrderRequest(
        @Schema(description = "Идентификатор клиента", example = "customer-1")
        String customerId,
        @Schema(description = "Сумма заказа", example = "1200")
        BigDecimal totalAmount,
        @Schema(description = "Приоритет заказа", example = "EXPRESS")
        OrderPriority priority,
        @Schema(description = "Признак доверенного клиента", example = "false")
        boolean trustedCustomer
) {
}
