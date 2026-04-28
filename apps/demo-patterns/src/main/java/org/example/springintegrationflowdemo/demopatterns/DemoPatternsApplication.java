package org.example.springintegrationflowdemo.demopatterns;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Точка входа для модуля, который показывает более составные
 * message-based patterns Spring Integration.
 */
@SpringBootApplication
public class DemoPatternsApplication {

    /**
     * Запускает приложение с примерами паттернов.
     *
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        SpringApplication.run(DemoPatternsApplication.class, args);
    }
}
