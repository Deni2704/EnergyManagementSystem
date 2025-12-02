package com.example.demo.services;

import com.example.demo.configs.RabbitMQConfig;
import com.example.demo.dto.DeviceSyncMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class DeviceSyncPublisher {

    private final RabbitTemplate rabbitTemplate;

    public void publishDeviceCreated(DeviceSyncMessage message) {
        log.info("Publishing device sync message: {}", message);
        rabbitTemplate.convertAndSend(
            RabbitMQConfig.SYNC_EXCHANGE,
            RabbitMQConfig.DEVICE_SYNC_ROUTING_KEY,
            message
        );
        log.info("Device sync message published successfully");
    }
}
