package com.example.demo.services;

import com.example.demo.configs.RabbitMQConfig;
import com.example.demo.dto.UserSyncMessage;
import com.example.demo.entities.SyncedUser;
import com.example.demo.repositories.SyncedUserRepository;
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
    private final DeviceService deviceService;

    @RabbitListener(queues = "device-user-sync-queue")
    public void consumeUserSync(UserSyncMessage message) {
        log.info("[DeviceService] Received user sync message: {}", message);
        
        try {
            if ("USER_DELETED".equals(message.getEventType())) {
                handleUserDeleted(message.getUserId());
            } else {
                SyncedUser syncedUser = new SyncedUser();
                syncedUser.setUserId(message.getUserId());
                syncedUser.setName(message.getName());
                syncedUser.setSyncedAt(LocalDateTime.now());
                
                syncedUserRepository.save(syncedUser);
                
                log.info("[DeviceService] User synced successfully: userId={}, name={}",
                    message.getUserId(), message.getName());
            }
        } catch (Exception e) {
            log.error("[DeviceService] Error syncing user: {}", e.getMessage(), e);
        }
    }
    
    private void handleUserDeleted(java.util.UUID userId) {
        log.info("🗑[DeviceService] Handling user deletion for userId: {}", userId);
        
        // Delete all devices for this user
        deviceService.deleteDevicesByUserId(userId);
        
        // Delete synced user
        syncedUserRepository.deleteById(userId);
        
        log.info("[DeviceService] User and associated devices deleted successfully: {}", userId);
    }
}
