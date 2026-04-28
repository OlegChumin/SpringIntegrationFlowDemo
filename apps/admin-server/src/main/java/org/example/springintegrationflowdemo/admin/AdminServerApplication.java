package org.example.springintegrationflowdemo.admin;

import de.codecentric.boot.admin.server.config.EnableAdminServer;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Точка входа для Spring Boot Admin Server.
 * <p>
 * Этот модуль нужен для централизованного обзора всех учебных приложений:
 * их health, beans, mappings, environment, metrics и других actuator endpoint-ов.
 */
@EnableAdminServer
@SpringBootApplication
public class AdminServerApplication {

    /**
     * Запускает Spring Boot Admin Server.
     *
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        SpringApplication.run(AdminServerApplication.class, args);
    }
}
