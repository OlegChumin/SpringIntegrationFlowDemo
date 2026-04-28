package org.example.springintegrationflowdemo.inventory.web;

import java.util.Map;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.springintegrationflowdemo.inventory.service.InventoryManagementService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Отдает текущие остатки для ручного исследования сценариев.
 */
@RestController
@RequestMapping("/api/inventory")
@Tag(name = "Inventory Service", description = "Endpoint-ы inventory-service для резерва и просмотра текущих остатков")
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
    @Operation(
            summary = "Получить текущие остатки по SKU",
            description = "Диагностический endpoint для ручной проверки того, как reserve и release влияют на in-memory остатки."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Карта остатков по SKU", content = @Content)
    })
    public Map<String, Integer> stock() {
        return inventoryManagementService.stockSnapshot();
    }
}
