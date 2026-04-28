package org.example.springintegrationflowdemo.admin;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Проверяет загрузку контекста admin-server.
 */
@DisplayName("admin-server: загрузка контекста")
@SpringBootTest
class AdminServerApplicationTest {

    @Test
    @DisplayName("должен поднимать Spring Boot Admin Server")
    void shouldLoadContext() {
    }
}
