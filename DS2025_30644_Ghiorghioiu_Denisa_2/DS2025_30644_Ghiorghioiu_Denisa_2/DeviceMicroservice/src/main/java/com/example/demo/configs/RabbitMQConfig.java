package com.example.demo.configs;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String SYNC_EXCHANGE = "sync-exchange";
    public static final String DEVICE_SYNC_ROUTING_KEY = "sync.device.created";
    public static final String USER_SYNC_ROUTING_KEY = "sync.user.created";

    @Bean
    public TopicExchange syncExchange() {
        return new TopicExchange(SYNC_EXCHANGE);
    }

    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter());
        return template;
    }
    @Bean
    public Queue userSyncQueue() {
        return new Queue("device-user-sync-queue", true);
    }

    @Bean
    public Binding userSyncBinding(Queue userSyncQueue, TopicExchange syncExchange) {
        return BindingBuilder.bind(userSyncQueue)
                .to(syncExchange)
                .with("sync.user.*");
    }
}
