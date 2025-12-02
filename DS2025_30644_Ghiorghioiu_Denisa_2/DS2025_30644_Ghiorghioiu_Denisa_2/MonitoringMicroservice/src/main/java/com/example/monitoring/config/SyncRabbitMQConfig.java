package com.example.monitoring.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SyncRabbitMQConfig {

    public static final String SYNC_EXCHANGE = "sync-exchange";
    public static final String USER_SYNC_QUEUE = "user-sync-queue";
    public static final String DEVICE_SYNC_QUEUE = "device-sync-queue";
    public static final String USER_SYNC_ROUTING_KEY = "sync.user.created";
    public static final String DEVICE_SYNC_ROUTING_KEY = "sync.device.created";

    @Bean(name = "syncTopicExchange")
    public TopicExchange syncExchange() {
        return new TopicExchange(SYNC_EXCHANGE);
    }

    @Bean
    public Queue userSyncQueue() {
        return new Queue(USER_SYNC_QUEUE, true);
    }

    @Bean
    public Queue deviceSyncQueue() {
        return new Queue(DEVICE_SYNC_QUEUE, true);
    }

    @Bean
    public Binding userSyncBinding(TopicExchange syncTopicExchange) {
        return BindingBuilder
            .bind(userSyncQueue())
            .to(syncTopicExchange)
            .with(USER_SYNC_ROUTING_KEY);
    }

    @Bean
    public Binding deviceSyncBinding(TopicExchange syncTopicExchange) {
        return BindingBuilder
            .bind(deviceSyncQueue())
            .to(syncTopicExchange)
            .with(DEVICE_SYNC_ROUTING_KEY);
    }

    @Bean(name = "syncJsonMessageConverter")
    public Jackson2JsonMessageConverter syncMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean(name = "syncRabbitTemplate")
    public RabbitTemplate syncRabbitTemplate(ConnectionFactory connectionFactory, 
                                             Jackson2JsonMessageConverter syncJsonMessageConverter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(syncJsonMessageConverter);
        return template;
    }
}
