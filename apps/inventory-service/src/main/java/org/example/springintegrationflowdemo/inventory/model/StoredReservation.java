package org.example.springintegrationflowdemo.inventory.model;

/**
 * Локальная запись о сделанном резервировании.
 *
 * @param sku код товара
 * @param quantity зарезервированное количество
 */
public record StoredReservation(String sku, int quantity) {
}
