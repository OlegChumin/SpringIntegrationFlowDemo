package org.example.springintegrationflowdemo.payment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Точка входа для payment-service.
 */
@SpringBootApplication
public class PaymentServiceApplication {

    /**
     * Запускает payment-service.
     *
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        SpringApplication.run(PaymentServiceApplication.class, args);
    }
}
