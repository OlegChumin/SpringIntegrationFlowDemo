package org.example.springintegrationflowdemo.contracts;

import java.math.BigDecimal;
import java.util.List;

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
public record CreateOrderRequest(
        String customerId,
        List<OrderItemRequest> items,
        BigDecimal totalAmount,
        String paymentToken,
        String shippingAddress,
        OrderPriority priority
) {
}
