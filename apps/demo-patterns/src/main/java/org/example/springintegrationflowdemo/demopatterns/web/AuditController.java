package org.example.springintegrationflowdemo.demopatterns.web;

import java.util.List;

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
    public List<AuditEntry> audit() {
        return auditTrailService.entries();
    }
}
