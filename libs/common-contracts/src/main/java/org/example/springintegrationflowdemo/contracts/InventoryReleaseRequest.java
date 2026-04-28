package org.example.springintegrationflowdemo.contracts;

import java.util.List;

/**
 * Компенсирующий запрос на снятие ранее сделанных резервов.
 *
 * @param orderId идентификатор заказа
 * @param reservationIds список резервов, которые нужно освободить
 * @param reason причина компенсации
 */
public record InventoryReleaseRequest(String orderId, List<String> reservationIds, String reason) {
}
