package org.example.springintegrationflowdemo.notification;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Точка входа для notification-service.
 */
@SpringBootApplication
public class NotificationServiceApplication {

    /**
     * Запускает notification-service.
     *
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        SpringApplication.run(NotificationServiceApplication.class, args);
    }
}
