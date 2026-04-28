package org.example.springintegrationflowdemo.contracts;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Компенсирующий запрос на снятие ранее сделанных резервов.
 *
 * @param orderId идентификатор заказа
 * @param reservationIds список резервов, которые нужно освободить
 * @param reason причина компенсации
 */
@Schema(description = "Компенсирующий запрос на снятие ранее сделанных резервов")
public record InventoryReleaseRequest(String orderId, List<String> reservationIds, String reason) {
}
