package org.example.springintegrationflowdemo.contracts;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Результат компенсации по inventory-service.
 *
 * @param orderId идентификатор заказа
 * @param releasedCount количество успешно освобожденных резервов
 * @param released флаг успешного завершения операции
 * @param message пояснение к результату
 */
@Schema(description = "Ответ inventory-service на release резервов")
public record InventoryReleaseResponse(String orderId, int releasedCount, boolean released, String message) {
}
