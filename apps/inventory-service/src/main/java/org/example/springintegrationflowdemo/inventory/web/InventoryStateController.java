package org.example.springintegrationflowdemo.inventory.web;

import java.util.Map;

import org.example.springintegrationflowdemo.inventory.service.InventoryManagementService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Отдает текущие остатки для ручного исследования сценариев.
 */
@RestController
@RequestMapping("/api/inventory")
public class InventoryStateController {

    private final InventoryManagementService inventoryManagementService;

    /**
     * Создает контроллер.
     *
     * @param inventoryManagementService сервис доступа к остаткам
     */
    public InventoryStateController(InventoryManagementService inventoryManagementService) {
        this.inventoryManagementService = inventoryManagementService;
    }

    /**
     * Возвращает снимок текущих остатков.
     *
     * @return map остатков по SKU
     */
    @GetMapping("/stock")
    public Map<String, Integer> stock() {
        return inventoryManagementService.stockSnapshot();
    }
}
