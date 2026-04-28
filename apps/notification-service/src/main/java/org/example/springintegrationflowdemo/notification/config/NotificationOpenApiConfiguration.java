package org.example.springintegrationflowdemo.notification.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Базовая OpenAPI-конфигурация для notification-service.
 */
@Configuration
public class NotificationOpenApiConfiguration {

    /**
     * Описывает API notification-service.
     *
     * @return OpenAPI metadata
     */
    @Bean
    public OpenAPI notificationOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Notification Service API")
                        .version("1.0")
                        .description("API чтения notification events, полученных из RabbitMQ."));
    }
}
