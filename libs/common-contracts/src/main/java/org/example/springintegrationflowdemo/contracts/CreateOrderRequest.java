package org.example.springintegrationflowdemo.contracts;

import java.math.BigDecimal;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Входной HTTP-запрос на создание заказа.
 * <p>
 * Этот DTO используется как стартовая точка для всего обучающего сценария.
 * Клиент отправляет его в orchestrator, а дальше Spring Integration Flow
 * превращает этот объект в сообщения, обогащает заголовками и направляет
 * по разным веткам.
 *
 * @param customerId идентификатор клиента
 * @param items список товарных позиций
 * @param totalAmount итоговая сумма заказа
 * @param paymentToken учебный токен оплаты; специальные значения могут
 *                     провоцировать отказ на стороне payment-service
 * @param shippingAddress адрес доставки; специальные значения могут
 *                        провоцировать отказ на стороне shipping-service
 * @param priority приоритет заказа
 */
@Schema(description = "Входной запрос на создание заказа в orchestrator")
public record CreateOrderRequest(
        @Schema(description = "Идентификатор клиента", example = "customer-1")
        String customerId,
        @Schema(description = "Товарные позиции заказа")
        List<OrderItemRequest> items,
        @Schema(description = "Полная сумма заказа", example = "106")
        BigDecimal totalAmount,
        @Schema(description = "Учебный платежный токен", example = "OK-1")
        String paymentToken,
        @Schema(description = "Адрес доставки", example = "Main Street 1")
        String shippingAddress,
        @Schema(description = "Приоритет обработки заказа", example = "STANDARD")
        OrderPriority priority
) {
}
