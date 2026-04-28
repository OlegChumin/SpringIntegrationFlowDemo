package org.example.springintegrationflowdemo.demobasic;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Точка входа для модуля с базовыми примерами Spring Integration Flow.
 * <p>
 * Этот модуль специально не уходит сразу в сетевые интеграции. Его задача -
 * показать самые базовые строительные блоки:
 * {@code gateway}, {@code channel}, {@code transformer}, {@code filter},
 * {@code service activator}, {@code router} и {@code errorChannel}.
 */
@SpringBootApplication
public class DemoBasicFlowApplication {

    /**
     * Запускает учебное приложение.
     *
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        SpringApplication.run(DemoBasicFlowApplication.class, args);
    }
}
