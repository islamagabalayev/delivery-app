package com.delivery.notification.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE = "order.exchange";

    public static final String CREATED_QUEUE = "notification.order-created.queue";
    public static final String ASSIGNED_QUEUE = "notification.order-assigned.queue";
    public static final String DELIVERED_QUEUE = "notification.order-delivered.queue";

    public static final String CREATED_KEY = "order.created";
    public static final String ASSIGNED_KEY = "order.assigned";
    public static final String DELIVERED_KEY = "order.delivered";

    @Bean
    public TopicExchange orderExchange() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    @Bean
    public Queue createdQueue() {
        return new Queue(CREATED_QUEUE);
    }

    @Bean
    public Queue assignedQueue() {
        return new Queue(ASSIGNED_QUEUE);
    }

    @Bean
    public Queue deliveredQueue() {
        return new Queue(DELIVERED_QUEUE);
    }

    @Bean
    public Binding createdBinding(Queue createdQueue, TopicExchange orderExchange) {
        return BindingBuilder.bind(createdQueue).to(orderExchange).with(CREATED_KEY);
    }

    @Bean
    public Binding assignedBinding(Queue assignedQueue, TopicExchange orderExchange) {
        return BindingBuilder.bind(assignedQueue).to(orderExchange).with(ASSIGNED_KEY);
    }

    @Bean
    public Binding deliveredBinding(Queue deliveredQueue, TopicExchange orderExchange) {
        return BindingBuilder.bind(deliveredQueue).to(orderExchange).with(DELIVERED_KEY);
    }

    @Bean
    public MessageConverter messageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
