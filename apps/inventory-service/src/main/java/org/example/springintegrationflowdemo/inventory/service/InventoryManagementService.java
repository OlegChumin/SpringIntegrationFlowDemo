package org.example.springintegrationflowdemo.inventory.service;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.example.springintegrationflowdemo.contracts.InventoryReleaseRequest;
import org.example.springintegrationflowdemo.contracts.InventoryReleaseResponse;
import org.example.springintegrationflowdemo.contracts.InventoryReservationRequest;
import org.example.springintegrationflowdemo.contracts.InventoryReservationResponse;
import org.example.springintegrationflowdemo.inventory.model.StoredReservation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Учебная реализация inventory-service с in-memory остатками.
 */
@Service
public class InventoryManagementService {

    private static final Logger log = LoggerFactory.getLogger(InventoryManagementService.class);

    private final Map<String, Integer> stock = new ConcurrentHashMap<>();
    private final Map<String, StoredReservation> reservations = new ConcurrentHashMap<>();

    /**
     * Создает сервис и заполняет учебные остатки.
     */
    public InventoryManagementService() {
        stock.put("BOOK-1", 10);
        stock.put("LAPTOP-1", 2);
        stock.put("PEN-1", 100);
        stock.put("OUT-1", 0);
    }

    /**
     * Пытается зарезервировать одну позицию.
     *
     * @param request входной запрос на резервирование
     * @return ответ о результате резерва
     */
    public synchronized InventoryReservationResponse reserve(InventoryReservationRequest request) {
        log.info("Processing reservation for order {} and sku {}", request.orderId(), request.sku());

        int available = stock.getOrDefault(request.sku(), 0);
        if (available < request.quantity()) {
            return new InventoryReservationResponse(
                    request.orderId(),
                    request.sku(),
                    request.quantity(),
                    false,
                    null,
                    "WH-01",
                    "Insufficient stock"
            );
        }

        stock.put(request.sku(), available - request.quantity());
        String reservationId = "res-" + UUID.randomUUID();
        reservations.put(reservationId, new StoredReservation(request.sku(), request.quantity()));

        return new InventoryReservationResponse(
                request.orderId(),
                request.sku(),
                request.quantity(),
                true,
                reservationId,
                "WH-01",
                "Reserved successfully"
        );
    }

    /**
     * Снимает ранее сделанные резервы.
     *
     * @param request запрос на компенсационное освобождение
     * @return результат операции release
     */
    public synchronized InventoryReleaseResponse release(InventoryReleaseRequest request) {
        log.info("Releasing reservations for order {}", request.orderId());

        int released = 0;
        for (String reservationId : request.reservationIds()) {
            StoredReservation storedReservation = reservations.remove(reservationId);
            if (storedReservation != null) {
                stock.merge(storedReservation.sku(), storedReservation.quantity(), Integer::sum);
                released++;
            }
        }

        return new InventoryReleaseResponse(
                request.orderId(),
                released,
                true,
                "Released %d reservation(s)".formatted(released)
        );
    }

    /**
     * Возвращает снимок остатков для ручной отладки.
     *
     * @return map текущих остатков
     */
    public Map<String, Integer> stockSnapshot() {
        return new LinkedHashMap<>(stock);
    }
}
