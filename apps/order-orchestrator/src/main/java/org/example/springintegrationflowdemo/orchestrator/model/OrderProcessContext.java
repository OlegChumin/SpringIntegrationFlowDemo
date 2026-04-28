package org.example.springintegrationflowdemo.orchestrator.model;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.example.springintegrationflowdemo.contracts.CreateOrderRequest;
import org.example.springintegrationflowdemo.contracts.InventoryReleaseRequest;
import org.example.springintegrationflowdemo.contracts.InventoryReleaseResponse;
import org.example.springintegrationflowdemo.contracts.InventoryReservationRequest;
import org.example.springintegrationflowdemo.contracts.InventoryReservationResponse;
import org.example.springintegrationflowdemo.contracts.OrderItemRequest;
import org.example.springintegrationflowdemo.contracts.PaymentChargeRequest;
import org.example.springintegrationflowdemo.contracts.PaymentChargeResponse;
import org.example.springintegrationflowdemo.contracts.PaymentChargeStatus;
import org.example.springintegrationflowdemo.contracts.PaymentRefundRequest;
import org.example.springintegrationflowdemo.contracts.PaymentRefundResponse;
import org.example.springintegrationflowdemo.contracts.ShipmentItem;
import org.example.springintegrationflowdemo.contracts.ShipmentRequest;
import org.example.springintegrationflowdemo.contracts.ShipmentResponse;

/**
 * Сквозной контекст оркестрации одного заказа.
 * <p>
 * Внутри flow payload не обязан оставаться тем же объектом, который пришел
 * по HTTP. Наоборот, учебно полезно явно показать отдельную модель
 * процесса, в которой постепенно накапливаются результаты внешних вызовов.
 */
public final class OrderProcessContext {

    private final String orderId;
    private final String correlationId;
    private final CreateOrderRequest request;
    private final List<InventoryReservationResponse> reservations;
    private final InventoryReleaseResponse releaseResponse;
    private final PaymentChargeResponse chargeResponse;
    private final PaymentRefundResponse refundResponse;
    private final ShipmentResponse shipmentResponse;
    private final String failureReason;

    /**
     * Создает новый процессный контекст.
     *
     * @param orderId идентификатор заказа
     * @param correlationId идентификатор корреляции
     * @param request исходный HTTP-запрос
     * @param reservations результаты резервирования
     * @param releaseResponse результат освобождения резервов
     * @param chargeResponse результат списания
     * @param refundResponse результат возврата
     * @param shipmentResponse результат создания отправления
     * @param failureReason зафиксированная причина отклонения или компенсации
     */
    public OrderProcessContext(
            String orderId,
            String correlationId,
            CreateOrderRequest request,
            List<InventoryReservationResponse> reservations,
            InventoryReleaseResponse releaseResponse,
            PaymentChargeResponse chargeResponse,
            PaymentRefundResponse refundResponse,
            ShipmentResponse shipmentResponse,
            String failureReason
    ) {
        this.orderId = orderId;
        this.correlationId = correlationId;
        this.request = request;
        this.reservations = reservations == null ? List.of() : List.copyOf(reservations);
        this.releaseResponse = releaseResponse;
        this.chargeResponse = chargeResponse;
        this.refundResponse = refundResponse;
        this.shipmentResponse = shipmentResponse;
        this.failureReason = failureReason;
    }

    /**
     * Создает начальный контекст из входного запроса.
     *
     * @param orderId идентификатор заказа
     * @param correlationId идентификатор корреляции
     * @param request исходный запрос
     * @return новый процессный контекст без внешних результатов
     */
    public static OrderProcessContext initial(String orderId, String correlationId, CreateOrderRequest request) {
        return new OrderProcessContext(orderId, correlationId, request, List.of(), null, null, null, null, null);
    }

    /**
     * Возвращает новый контекст с результатами резервирования.
     *
     * @param newReservations результаты резервирования
     * @return обновленный контекст
     */
    public OrderProcessContext withReservations(List<InventoryReservationResponse> newReservations) {
        return new OrderProcessContext(orderId, correlationId, request, newReservations, releaseResponse,
                chargeResponse, refundResponse, shipmentResponse, failureReason);
    }

    /**
     * Возвращает новый контекст с результатом освобождения резервов.
     *
     * @param newReleaseResponse результат компенсации по inventory-service
     * @return обновленный контекст
     */
    public OrderProcessContext withReleaseResponse(InventoryReleaseResponse newReleaseResponse) {
        return new OrderProcessContext(orderId, correlationId, request, reservations, newReleaseResponse,
                chargeResponse, refundResponse, shipmentResponse, failureReason);
    }

    /**
     * Возвращает новый контекст с результатом оплаты.
     *
     * @param newChargeResponse результат списания
     * @return обновленный контекст
     */
    public OrderProcessContext withChargeResponse(PaymentChargeResponse newChargeResponse) {
        return new OrderProcessContext(orderId, correlationId, request, reservations, releaseResponse,
                newChargeResponse, refundResponse, shipmentResponse, failureReason);
    }

    /**
     * Возвращает новый контекст с результатом возврата.
     *
     * @param newRefundResponse результат возврата
     * @return обновленный контекст
     */
    public OrderProcessContext withRefundResponse(PaymentRefundResponse newRefundResponse) {
        return new OrderProcessContext(orderId, correlationId, request, reservations, releaseResponse,
                chargeResponse, newRefundResponse, shipmentResponse, failureReason);
    }

    /**
     * Возвращает новый контекст с результатом отгрузки.
     *
     * @param newShipmentResponse результат создания отправления
     * @return обновленный контекст
     */
    public OrderProcessContext withShipmentResponse(ShipmentResponse newShipmentResponse) {
        return new OrderProcessContext(orderId, correlationId, request, reservations, releaseResponse,
                chargeResponse, refundResponse, newShipmentResponse, failureReason);
    }

    /**
     * Возвращает новый контекст с зафиксированной причиной ошибки.
     *
     * @param newFailureReason пояснение причины отклонения
     * @return обновленный контекст
     */
    public OrderProcessContext withFailureReason(String newFailureReason) {
        return new OrderProcessContext(orderId, correlationId, request, reservations, releaseResponse,
                chargeResponse, refundResponse, shipmentResponse, newFailureReason);
    }

    /**
     * Превращает товарные позиции заказа в список сообщений на резервирование.
     *
     * @return список запросов на резервирование
     */
    public List<InventoryReservationRequest> toReservationRequests() {
        return request.items().stream()
                .map(item -> new InventoryReservationRequest(orderId, item.sku(), item.quantity()))
                .toList();
    }

    /**
     * Создает запрос на списание средств.
     *
     * @return DTO для payment-service
     */
    public PaymentChargeRequest toChargeRequest() {
        return new PaymentChargeRequest(orderId, request.customerId(), request.totalAmount(), request.paymentToken());
    }

    /**
     * Создает запрос на возврат средств.
     *
     * @return DTO для payment-service
     */
    public PaymentRefundRequest toRefundRequest() {
        String transactionId = chargeResponse == null ? null : chargeResponse.transactionId();
        return new PaymentRefundRequest(orderId, transactionId, request.totalAmount(), failureReason);
    }

    /**
     * Создает запрос на компенсационное снятие резервов.
     *
     * @return DTO для inventory-service
     */
    public InventoryReleaseRequest toReleaseRequest() {
        List<String> reservationIds = reservations.stream()
                .map(InventoryReservationResponse::reservationId)
                .filter(Objects::nonNull)
                .toList();

        return new InventoryReleaseRequest(orderId, reservationIds, failureReason);
    }

    /**
     * Создает запрос на отгрузку.
     *
     * @return DTO для shipping-service
     */
    public ShipmentRequest toShipmentRequest() {
        List<ShipmentItem> shipmentItems = request.items().stream()
                .map(this::toShipmentItem)
                .toList();

        return new ShipmentRequest(orderId, request.customerId(), request.shippingAddress(), shipmentItems, request.priority());
    }

    /**
     * Проверяет, что все позиции были зарезервированы.
     *
     * @return {@code true}, если резервирование успешно по всем позициям
     */
    public boolean allReservationsSuccessful() {
        return !reservations.isEmpty() && reservations.stream().allMatch(InventoryReservationResponse::reserved);
    }

    /**
     * Проверяет, что списание средств прошло успешно.
     *
     * @return {@code true}, если charge выполнен
     */
    public boolean paymentSuccessful() {
        return chargeResponse != null && chargeResponse.status() == PaymentChargeStatus.CHARGED;
    }

    /**
     * Проверяет, что отгрузка создана успешно.
     *
     * @return {@code true}, если shipment создан
     */
    public boolean shipmentSuccessful() {
        return shipmentResponse != null && "CREATED".equalsIgnoreCase(shipmentResponse.status());
    }

    /**
     * Возвращает список строковых пояснений по резервированию.
     *
     * @return строка с проблемными позициями
     */
    public String reservationSummary() {
        return reservations.stream()
                .filter(response -> !response.reserved())
                .map(response -> "%s: %s".formatted(response.sku(), response.reason()))
                .collect(Collectors.joining(", "));
    }

    /**
     * Возвращает идентификатор заказа.
     *
     * @return идентификатор заказа
     */
    public String getOrderId() {
        return orderId;
    }

    /**
     * Возвращает идентификатор корреляции.
     *
     * @return идентификатор корреляции
     */
    public String getCorrelationId() {
        return correlationId;
    }

    /**
     * Возвращает исходный запрос.
     *
     * @return исходный запрос
     */
    public CreateOrderRequest getRequest() {
        return request;
    }

    /**
     * Возвращает результаты резервирования.
     *
     * @return список резервов
     */
    public List<InventoryReservationResponse> getReservations() {
        return reservations;
    }

    /**
     * Возвращает результат release-операции.
     *
     * @return ответ inventory-service на release
     */
    public InventoryReleaseResponse getReleaseResponse() {
        return releaseResponse;
    }

    /**
     * Возвращает результат оплаты.
     *
     * @return ответ payment-service на charge
     */
    public PaymentChargeResponse getChargeResponse() {
        return chargeResponse;
    }

    /**
     * Возвращает результат возврата средств.
     *
     * @return ответ payment-service на refund
     */
    public PaymentRefundResponse getRefundResponse() {
        return refundResponse;
    }

    /**
     * Возвращает результат отгрузки.
     *
     * @return ответ shipping-service
     */
    public ShipmentResponse getShipmentResponse() {
        return shipmentResponse;
    }

    /**
     * Возвращает зафиксированную причину сбоя.
     *
     * @return причина отклонения или компенсации
     */
    public String getFailureReason() {
        return failureReason;
    }

    private ShipmentItem toShipmentItem(OrderItemRequest item) {
        return new ShipmentItem(item.sku(), item.quantity());
    }
}
