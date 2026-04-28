package org.example.springintegrationflowdemo.notification.web;

import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Notification Service", description = "Endpoint-ы notification-service для чтения событий, пришедших из RabbitMQ")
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
    @Operation(
            summary = "Получить накопленные notification events",
            description = "Возвращает события, которые notification-service уже прочитал из RabbitMQ через Spring Integration AMQP flow."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Список прочитанных событий",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = NotificationEvent.class))))
    })
    public List<NotificationEvent> notifications() {
        return notificationRecorderService.events();
    }
}
