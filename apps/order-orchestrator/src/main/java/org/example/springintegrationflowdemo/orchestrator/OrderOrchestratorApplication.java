package org.example.springintegrationflowdemo.orchestrator;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Точка входа для оркестратора заказа.
 * <p>
 * Именно здесь собран основной учебный сценарий, который показывает,
 * как Spring Integration связывает несколько внешних сервисов в один
 * message-driven бизнес-процесс.
 */
@SpringBootApplication
public class OrderOrchestratorApplication {

    /**
     * Запускает оркестратор.
     *
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        SpringApplication.run(OrderOrchestratorApplication.class, args);
    }
}
