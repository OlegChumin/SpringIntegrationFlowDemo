package org.example.springintegrationflowdemo.demopatterns.model;

/**
 * Запись аудита для демонстрации tap и publish-subscribe веток.
 *
 * @param type тип события аудита
 * @param details подробности события
 */
public record AuditEntry(String type, String details) {
}
