package org.example.springintegrationflowdemo.notification.config;

import org.example.springintegrationflowdemo.contracts.MessagingTopology;
import org.example.springintegrationflowdemo.notification.service.NotificationRecorderService;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.amqp.dsl.Amqp;
import org.springframework.integration.dsl.IntegrationFlow;

/**
 * Собирает RabbitMQ inbound flow notification-service.
 */
@Configuration
public class NotificationFlowConfiguration {

    /**
     * Создает exchange для order events.
     *
     * @return direct exchange
     */
    @Bean
    public DirectExchange orderEventsExchange() {
        return new DirectExchange(MessagingTopology.ORDER_EVENTS_EXCHANGE, true, false);
    }

    /**
     * Создает очередь уведомлений.
     *
     * @return durable queue
     */
    @Bean
    public Queue orderNotificationsQueue() {
        return new Queue(MessagingTopology.ORDER_NOTIFICATIONS_QUEUE, true);
    }

    /**
     * Привязывает очередь к exchange.
     *
     * @param queue очередь уведомлений
     * @param exchange exchange событий
     * @return binding
     */
    @Bean
    public Binding orderNotificationBinding(Queue queue, DirectExchange exchange) {
        return BindingBuilder.bind(queue).to(exchange).with(MessagingTopology.ORDER_NOTIFICATIONS_ROUTING_KEY);
    }

    /**
     * Flow чтения сообщений из RabbitMQ.
     *
     * @param connectionFactory фабрика подключений к RabbitMQ
     * @param notificationRecorderService сервис записи уведомлений
     * @return AMQP inbound flow
     */
    @Bean
    public IntegrationFlow notificationInboundFlow(
            ConnectionFactory connectionFactory,
            NotificationRecorderService notificationRecorderService
    ) {
        return IntegrationFlow.from(Amqp.inboundAdapter(connectionFactory, orderNotificationsQueue())
                        .messageConverter(new JacksonJsonMessageConverter()))
                .handle(notificationRecorderService, "record")
                .get();
    }
}
