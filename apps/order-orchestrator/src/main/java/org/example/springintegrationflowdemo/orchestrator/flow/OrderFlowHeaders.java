package org.example.springintegrationflowdemo.orchestrator.flow;

/**
 * Локальные имена заголовков, которыми оркестратор обогащает сообщения.
 */
public final class OrderFlowHeaders {

    /**
     * Заголовок с идентификатором корреляции.
     */
    public static final String CORRELATION_ID = "correlationId";

    /**
     * Заголовок с идентификатором заказа.
     */
    public static final String ORDER_ID = "orderId";

    /**
     * Заголовок с текущим доменным контекстом обработки.
     */
    public static final String ORDER_CONTEXT = "orderContext";

    private OrderFlowHeaders() {
    }
}
