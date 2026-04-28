package org.example.springintegrationflowdemo.notification;

import java.time.OffsetDateTime;

import org.example.springintegrationflowdemo.contracts.NotificationEvent;
import org.example.springintegrationflowdemo.notification.service.NotificationRecorderService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Проверяет локальную запись уведомлений без поднятия брокера.
 */
@DisplayName("notification-service: локальная запись уведомлений")
class NotificationRecorderServiceTest {

    @Test
    @DisplayName("должен сохранять входящее уведомление")
    void shouldStoreIncomingNotification() {
        NotificationRecorderService service = new NotificationRecorderService();
        NotificationEvent event = new NotificationEvent("ord-1", "ORDER_COMPLETED", "Done", "corr-1", OffsetDateTime.now());

        service.record(event);

        assertThat(service.events()).hasSize(1);
        assertThat(service.events().getFirst().eventType()).isEqualTo("ORDER_COMPLETED");
    }
}
