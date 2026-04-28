package org.example.springintegrationflowdemo.demobasic.api;

/**
 * Ответ базового учебного flow.
 *
 * @param correlationId корреляционный идентификатор сообщения
 * @param route ветка маршрутизации, через которую прошел заказ
 * @param approved флаг успешной обработки
 * @param message человекочитаемый результат
 */
public record BasicOrderResponse(String correlationId, String route, boolean approved, String message) {
}
