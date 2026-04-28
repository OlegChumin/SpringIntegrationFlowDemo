package org.example.springintegrationflowdemo.shipping;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Точка входа для shipping-service.
 */
@SpringBootApplication
public class ShippingServiceApplication {

    /**
     * Запускает shipping-service.
     *
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        SpringApplication.run(ShippingServiceApplication.class, args);
    }
}
