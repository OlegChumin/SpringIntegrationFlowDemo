package org.example.springintegrationflowdemo.demobasic.api;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Ответ базового учебного flow.
 *
 * @param correlationId корреляционный идентификатор сообщения
 * @param route ветка маршрутизации, через которую прошел заказ
 * @param approved флаг успешной обработки
 * @param message человекочитаемый результат
 */
@Schema(description = "Ответ базового flow после маршрутизации и обработки")
public record BasicOrderResponse(String correlationId, String route, boolean approved, String message) {
}
