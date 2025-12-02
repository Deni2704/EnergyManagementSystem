package com.example.monitoring.services;

import com.example.monitoring.config.SyncRabbitMQConfig;
import com.example.monitoring.dto.DeviceSyncMessage;
import com.example.monitoring.entities.SyncedDevice;
import com.example.monitoring.repositories.SyncedDeviceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class DeviceSyncConsumer {

    private final SyncedDeviceRepository syncedDeviceRepository;

    @RabbitListener(queues = SyncRabbitMQConfig.DEVICE_SYNC_QUEUE)
    public void consumeDeviceSync(DeviceSyncMessage message) {
        log.info("Received device sync message: {}", message);
        
        try {
            SyncedDevice syncedDevice = new SyncedDevice();
            syncedDevice.setDeviceId(message.getDeviceId());
            syncedDevice.setDescription(message.getDescription());
            syncedDevice.setAddress(message.getAddress());
            syncedDevice.setMaxHourlyConsumption(message.getMaxHourlyConsumption());
            syncedDevice.setUserId(message.getUserId());
            syncedDevice.setSyncedAt(LocalDateTime.now());
            
            syncedDeviceRepository.save(syncedDevice);
            
            log.info("Device synced successfully: deviceId={}, description={}",
                message.getDeviceId(), message.getDescription());
        } catch (Exception e) {
            log.error("Error syncing device: {}", e.getMessage(), e);
        }
    }
}
