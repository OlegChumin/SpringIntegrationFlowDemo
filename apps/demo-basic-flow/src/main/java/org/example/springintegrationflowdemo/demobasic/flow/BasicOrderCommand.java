package org.example.springintegrationflowdemo.demobasic.flow;

import java.math.BigDecimal;

import org.example.springintegrationflowdemo.contracts.OrderPriority;

/**
 * Внутренняя командная модель, в которую transformer превращает входной DTO.
 * <p>
 * Смысл такого преобразования в том, что внешний контракт почти всегда
 * отличается от внутренней модели интеграционного пайплайна. В реальных
 * системах именно здесь часто добавляют нормализацию, вычисленные признаки
 * и данные для последующей маршрутизации.
 *
 * @param customerId идентификатор клиента
 * @param totalAmount сумма заказа
 * @param priority приоритет обработки
 * @param trustedCustomer признак доверенного клиента
 * @param riskLevel вычисленный уровень риска
 */
public record BasicOrderCommand(
        String customerId,
        BigDecimal totalAmount,
        OrderPriority priority,
        boolean trustedCustomer,
        String riskLevel
) {
}
