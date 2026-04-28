package org.example.springintegrationflowdemo.contracts;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Ответ inventory-service по результату резервирования конкретной позиции.
 *
 * @param orderId идентификатор заказа
 * @param sku код товара
 * @param requestedQuantity исходно запрошенное количество
 * @param reserved флаг успешного резервирования
 * @param reservationId идентификатор резерва; нужен для компенсации
 * @param warehouseCode склад, который обслуживает резерв
 * @param reason текстовая причина отказа или пояснение результата
 */
@Schema(description = "Результат попытки резервирования товара на складе")
public record InventoryReservationResponse(
        String orderId,
        String sku,
        int requestedQuantity,
        boolean reserved,
        String reservationId,
        String warehouseCode,
        String reason
) {
}
