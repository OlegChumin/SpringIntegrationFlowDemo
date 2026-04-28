package org.example.springintegrationflowdemo.contracts;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Финальный ответ orchestrator клиенту.
 * <p>
 * Полевая модель сделана намеренно подробной: для учебного проекта важно
 * видеть не только общий статус, но и какие именно интеграционные шаги
 * уже успели выполниться к моменту ответа.
 *
 * @param orderId идентификатор заказа
 * @param correlationId идентификатор корреляции для трассировки сообщения
 * @param status итоговый статус бизнес-процесса
 * @param message краткое текстовое описание результата
 * @param reservations результаты резервирования по товарным позициям
 * @param releaseResponse результат снятия резервов при компенсации
 * @param chargeResponse результат оплаты, если шаг был достигнут
 * @param refundResponse результат возврата, если сработала компенсация
 * @param shipmentResponse результат создания отправления, если шаг был достигнут
 */
@Schema(description = "Финальный ответ orchestrator клиенту по результату полного flow")
public record OrderResponse(
        String orderId,
        String correlationId,
        OrderStatus status,
        String message,
        List<InventoryReservationResponse> reservations,
        InventoryReleaseResponse releaseResponse,
        PaymentChargeResponse chargeResponse,
        PaymentRefundResponse refundResponse,
        ShipmentResponse shipmentResponse
) {
}
