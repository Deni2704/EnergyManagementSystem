package com.example.demo.services;

import com.example.demo.config.RabbitMQConfig;
import com.example.demo.dto.UserSyncMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserSyncPublisher {

    private final RabbitTemplate rabbitTemplate;

    public void publishUserCreated(UserSyncMessage message) {
        System.out.println("Publishing user sync message: {}" + message);
        rabbitTemplate.convertAndSend(
            RabbitMQConfig.SYNC_EXCHANGE,
            RabbitMQConfig.USER_SYNC_ROUTING_KEY,
            message
        );
        log.info("User sync message published successfully");
    }

    public void publishUserDeleted(UserSyncMessage message) {
        System.out.println("Publishing user deletion message: {}" + message);
        rabbitTemplate.convertAndSend(
            RabbitMQConfig.SYNC_EXCHANGE,
            "sync.user.deleted",
            message
        );
        log.info("User deletion message published successfully");
    }
}
