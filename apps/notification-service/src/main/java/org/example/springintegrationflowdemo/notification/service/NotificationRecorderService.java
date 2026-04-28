package org.example.springintegrationflowdemo.notification.service;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.example.springintegrationflowdemo.contracts.NotificationEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Хранит уведомления, полученные из RabbitMQ.
 */
@Service
public class NotificationRecorderService {

    private static final Logger log = LoggerFactory.getLogger(NotificationRecorderService.class);

    private final CopyOnWriteArrayList<NotificationEvent> events = new CopyOnWriteArrayList<>();

    /**
     * Сохраняет событие из очереди.
     *
     * @param event доменное событие уведомления
     */
    public void record(NotificationEvent event) {
        log.info("Recording notification {} for order {}", event.eventType(), event.orderId());
        events.add(event);
    }

    /**
     * Возвращает накопленные уведомления.
     *
     * @return снимок уведомлений
     */
    public List<NotificationEvent> events() {
        return List.copyOf(events);
    }
}
