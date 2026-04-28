package org.example.springintegrationflowdemo.contracts;

/**
 * Результат компенсации по inventory-service.
 *
 * @param orderId идентификатор заказа
 * @param releasedCount количество успешно освобожденных резервов
 * @param released флаг успешного завершения операции
 * @param message пояснение к результату
 */
public record InventoryReleaseResponse(String orderId, int releasedCount, boolean released, String message) {
}
