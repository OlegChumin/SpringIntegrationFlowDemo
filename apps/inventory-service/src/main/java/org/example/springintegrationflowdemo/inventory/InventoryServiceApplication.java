package org.example.springintegrationflowdemo.inventory;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Точка входа для inventory-service.
 */
@SpringBootApplication
public class InventoryServiceApplication {

    /**
     * Запускает inventory-service.
     *
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        SpringApplication.run(InventoryServiceApplication.class, args);
    }
}
