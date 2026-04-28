package org.example.springintegrationflowdemo.contracts;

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
