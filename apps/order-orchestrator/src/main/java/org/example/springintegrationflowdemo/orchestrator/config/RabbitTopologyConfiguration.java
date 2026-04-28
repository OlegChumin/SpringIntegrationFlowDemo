package org.example.springintegrationflowdemo.orchestrator.config;

import org.example.springintegrationflowdemo.contracts.MessagingTopology;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Объявляет RabbitMQ topology и JSON-конвертер для событий уведомлений.
 */
@Configuration
public class RabbitTopologyConfiguration {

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
     * @param exchange direct exchange
     * @return binding
     */
    @Bean
    public Binding orderNotificationBinding(Queue queue, DirectExchange exchange) {
        return BindingBuilder.bind(queue).to(exchange).with(MessagingTopology.ORDER_NOTIFICATIONS_ROUTING_KEY);
    }

    /**
     * Создает RabbitTemplate с JSON-конвертером.
     *
     * @param connectionFactory фабрика подключений
     * @return template для отправки событий
     */
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(new JacksonJsonMessageConverter());
        return rabbitTemplate;
    }
}
