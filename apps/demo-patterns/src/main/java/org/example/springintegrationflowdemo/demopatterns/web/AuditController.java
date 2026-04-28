package org.example.springintegrationflowdemo.demopatterns.web;

import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.springintegrationflowdemo.demopatterns.model.AuditEntry;
import org.example.springintegrationflowdemo.demopatterns.service.QuoteAuditTrailService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Отдает накопленный аудит, чтобы было видно работу tap и publish-subscribe.
 */
@RestController
@RequestMapping("/demo/patterns")
@Tag(name = "Demo Patterns", description = "Endpoint-ы для изучения splitter, aggregator, publish-subscribe и wireTap")
public class AuditController {

    private final QuoteAuditTrailService auditTrailService;

    /**
     * Создает контроллер.
     *
     * @param auditTrailService сервис доступа к учебному аудиту
     */
    public AuditController(QuoteAuditTrailService auditTrailService) {
        this.auditTrailService = auditTrailService;
    }

    /**
     * Возвращает журнал сообщений.
     *
     * @return список записей аудита
     */
    @GetMapping("/audit")
    @Operation(
            summary = "Получить журнал аудита flow",
            description = "Показывает, как wireTap и publish-subscribe разветвляют сообщения в отдельную audit-ветку."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Список записей аудита",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = AuditEntry.class))))
    })
    public List<AuditEntry> audit() {
        return auditTrailService.entries();
    }
}
