package org.example.springintegrationflowdemo.contracts;

/**
 * Общие имена exchange, queue и routing key для учебной RabbitMQ-интеграции.
 * <p>
 * Вынесение таких имен в общий модуль полезно не только для повторного
 * использования. Это еще и хороший способ явно показать, что интеграционный
 * контракт состоит не только из DTO, но и из договоренностей по транспорту.
 */
public final class MessagingTopology {

    /**
     * Имя exchange, через который orchestrator публикует доменные события.
     */
    public static final String ORDER_EVENTS_EXCHANGE = "order.events.exchange";

    /**
     * Имя очереди, из которой notification-service читает события.
     */
    public static final String ORDER_NOTIFICATIONS_QUEUE = "order.notifications.queue";

    /**
     * Routing key для маршрутизации уведомлений.
     */
    public static final String ORDER_NOTIFICATIONS_ROUTING_KEY = "order.notifications";

    private MessagingTopology() {
    }
}
