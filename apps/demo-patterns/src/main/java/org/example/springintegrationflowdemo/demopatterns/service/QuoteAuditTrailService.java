package org.example.springintegrationflowdemo.demopatterns.service;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.example.springintegrationflowdemo.demopatterns.api.QuoteRequest;
import org.example.springintegrationflowdemo.demopatterns.model.AuditEntry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Service;

/**
 * Хранит и пишет в лог учебный аудит прохождения сообщений.
 */
@Service
public class QuoteAuditTrailService {

    private static final Logger log = LoggerFactory.getLogger(QuoteAuditTrailService.class);

    private final CopyOnWriteArrayList<AuditEntry> entries = new CopyOnWriteArrayList<>();

    /**
     * Фиксирует приход исходного запроса в отдельной ветке publish-subscribe.
     *
     * @param request исходный запрос
     */
    public void recordReceipt(QuoteRequest request) {
        String details = "Received quote request for customer %s with %d items"
                .formatted(request.customerId(), request.items().size());
        log.info(details);
        entries.add(new AuditEntry("receipt", details));
    }

    /**
     * Фиксирует wire tap на сыром сообщении еще до разветвления основного flow.
     *
     * @param message исходное сообщение
     */
    public void recordTap(Message<?> message) {
        String details = "Tapped message with payload type %s".formatted(message.getPayload().getClass().getSimpleName());
        log.info(details);
        entries.add(new AuditEntry("tap", details));
    }

    /**
     * Возвращает накопленные записи аудита.
     *
     * @return неизменяемое представление текущего аудита
     */
    public List<AuditEntry> entries() {
        return List.copyOf(entries);
    }
}
