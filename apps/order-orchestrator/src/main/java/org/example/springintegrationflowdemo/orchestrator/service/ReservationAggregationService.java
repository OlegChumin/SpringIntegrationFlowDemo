package org.example.springintegrationflowdemo.orchestrator.service;

import java.util.List;

import org.example.springintegrationflowdemo.contracts.InventoryReservationResponse;
import org.example.springintegrationflowdemo.orchestrator.flow.OrderFlowHeaders;
import org.example.springintegrationflowdemo.orchestrator.model.OrderProcessContext;
import org.springframework.integration.store.MessageGroup;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Service;

/**
 * Собирает ответы inventory-service обратно в единый контекст заказа.
 */
@Service
public class ReservationAggregationService {

    /**
     * Обновляет процессный контекст результатами резервирования.
     *
     * @param group группа сообщений после aggregator
     * @return обновленный процессный контекст
     */
    public OrderProcessContext merge(MessageGroup group) {
        List<InventoryReservationResponse> reservations = group.getMessages().stream()
                .map(Message::getPayload)
                .map(InventoryReservationResponse.class::cast)
                .toList();

        Message<?> first = group.getOne();
        OrderProcessContext originalContext = first.getHeaders().get(OrderFlowHeaders.ORDER_CONTEXT, OrderProcessContext.class);
        return originalContext.withReservations(reservations);
    }
}
