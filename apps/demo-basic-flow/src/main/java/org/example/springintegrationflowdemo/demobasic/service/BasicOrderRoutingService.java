package org.example.springintegrationflowdemo.demobasic.service;

import org.example.springintegrationflowdemo.contracts.OrderPriority;
import org.example.springintegrationflowdemo.demobasic.flow.BasicOrderCommand;
import org.springframework.stereotype.Component;

/**
 * Вычисляет имя ветки маршрута.
 */
@Component
public class BasicOrderRoutingService {

    /**
     * Возвращает имя канала-ветки, которое будет использовано router.
     *
     * @param command внутренняя команда заказа
     * @return имя логической ветки маршрутизации
     */
    public String route(BasicOrderCommand command) {
        return command.priority() == OrderPriority.EXPRESS ? "express" : "standard";
    }
}
