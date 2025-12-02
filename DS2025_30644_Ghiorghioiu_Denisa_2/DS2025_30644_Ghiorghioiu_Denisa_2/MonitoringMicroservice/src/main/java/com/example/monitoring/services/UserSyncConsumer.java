package com.example.monitoring.services;

import com.example.monitoring.config.SyncRabbitMQConfig;
import com.example.monitoring.dto.UserSyncMessage;
import com.example.monitoring.entities.SyncedUser;
import com.example.monitoring.repositories.SyncedUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserSyncConsumer {

    private final SyncedUserRepository syncedUserRepository;

    @RabbitListener(queues = SyncRabbitMQConfig.USER_SYNC_QUEUE)
    public void consumeUserSync(UserSyncMessage message) {
        log.info("Received user sync message: {}", message);
        
        try {
            SyncedUser syncedUser = new SyncedUser();
            syncedUser.setUserId(message.getUserId());
            syncedUser.setName(message.getName());
            syncedUser.setEmail(message.getEmail());
            syncedUser.setSyncedAt(LocalDateTime.now());
            
            syncedUserRepository.save(syncedUser);
            
            log.info("User synced successfully: userId={}, name={}",
                message.getUserId(), message.getName());
        } catch (Exception e) {
            log.error("Error syncing user: {}", e.getMessage(), e);
        }
    }
}
