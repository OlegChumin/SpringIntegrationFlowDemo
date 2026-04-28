package org.example.springintegrationflowdemo.notification.web;

import java.util.List;

import org.example.springintegrationflowdemo.contracts.NotificationEvent;
import org.example.springintegrationflowdemo.notification.service.NotificationRecorderService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Отдает полученные уведомления для ручной проверки сценариев.
 */
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationRecorderService notificationRecorderService;

    /**
     * Создает контроллер.
     *
     * @param notificationRecorderService сервис доступа к уведомлениям
     */
    public NotificationController(NotificationRecorderService notificationRecorderService) {
        this.notificationRecorderService = notificationRecorderService;
    }

    /**
     * Возвращает список полученных уведомлений.
     *
     * @return накопленные уведомления
     */
    @GetMapping
    public List<NotificationEvent> notifications() {
        return notificationRecorderService.events();
    }
}
