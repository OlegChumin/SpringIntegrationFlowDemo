package org.example.springintegrationflowdemo.demopatterns.model;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Запись аудита для демонстрации tap и publish-subscribe веток.
 *
 * @param type тип события аудита
 * @param details подробности события
 */
@Schema(description = "Запись учебного аудита прохождения сообщения по flow")
public record AuditEntry(String type, String details) {
}
