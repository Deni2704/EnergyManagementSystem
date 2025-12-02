package com.example.demo.services;

import com.example.demo.dtos.DeviceDTO;
import com.example.demo.dtos.DeviceDetailsDTO;
import com.example.demo.dtos.builders.DeviceBuilder;
import com.example.demo.entities.Device;
import com.example.demo.repositories.DeviceRepository;
import com.example.demo.repositories.SyncedUserRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class DeviceService {
    private static final Logger LOGGER = LoggerFactory.getLogger(DeviceService.class);
    private final DeviceRepository deviceRepository;
    private final SyncedUserRepository syncedUserRepository;
    private final DeviceSyncPublisher deviceSyncPublisher;

    @Autowired
    public DeviceService(DeviceRepository deviceRepository, SyncedUserRepository syncedUserRepository, DeviceSyncPublisher deviceSyncPublisher) {
        this.deviceRepository = deviceRepository;
        this.syncedUserRepository = syncedUserRepository;
        this.deviceSyncPublisher = deviceSyncPublisher;
    }

    public List<DeviceDTO> findDevices() {
        List<Device> deviceList = deviceRepository.findAll();
        return deviceList.stream()
                .map(DeviceBuilder::toDeviceDTO)
                .collect(Collectors.toList());
    }

    public DeviceDetailsDTO findDeviceById(UUID id) {
        Optional<Device> deviceOptional = deviceRepository.findById(id);
        if (!deviceOptional.isPresent()) {
            LOGGER.error("Device with id {} was not found in db", id);
            throw new NoSuchElementException(Device.class.getSimpleName() + " with id: " + id);        }
        return DeviceBuilder.toDeviceDetailsDTO(deviceOptional.get());
    }

    public UUID insert(DeviceDetailsDTO deviceDTO) {
        if (!syncedUserRepository.existsById(deviceDTO.getUserId())) {
            throw new RuntimeException("User does not exist!");
        }

        Device device = DeviceBuilder.toEntity(deviceDTO);
        device = deviceRepository.save(device);
        LOGGER.debug("Device with id {} was inserted in db", device.getId());
        
        // Publish sync message
        com.example.demo.dto.DeviceSyncMessage syncMessage = new com.example.demo.dto.DeviceSyncMessage(
            device.getId(),
            device.getDescription(),
            device.getMaxConsumption(),
            device.getUserId(),
            "DEVICE_CREATED"
        );
        deviceSyncPublisher.publishDeviceCreated(syncMessage);
        
        return device.getId();
    }
    public List<DeviceDTO> getDevicesByUser(UUID userId) {
        if (!syncedUserRepository.existsById(userId)) {
            throw new RuntimeException("User does not exist!");
        }
        return deviceRepository.findByUserId(userId)
                .stream()
                .map(DeviceBuilder::toDeviceDTO)
                .collect(Collectors.toList());
    }

    public void delete(UUID id) {
        if (!deviceRepository.existsById(id)) {
            throw new NoSuchElementException(Device.class.getSimpleName() + " with id: " + id);        }
        deviceRepository.deleteById(id);
        LOGGER.debug("Device with id {} was deleted", id);
    }

    public DeviceDetailsDTO update(UUID id, DeviceDetailsDTO deviceDetailsDTO) {
        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException(Device.class.getSimpleName() + " with id: " + id));
        device.setDeviceName(deviceDetailsDTO.getName());
        device.setDescription(deviceDetailsDTO.getDescription());
        device.setMaxConsumption(deviceDetailsDTO.getMaxConsumption()); // <-- adăugat

        Device updatedDevice = deviceRepository.save(device);
        LOGGER.debug("Device with id {} was updated", id);
        return DeviceBuilder.toDeviceDetailsDTO(updatedDevice);
    }

    public DeviceDetailsDTO partialUpdate(UUID id, DeviceDetailsDTO deviceDetailsDTO) {
        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException(Device.class.getSimpleName() + " with id: " + id));
        if (deviceDetailsDTO.getName() != null) {
            device.setDeviceName(deviceDetailsDTO.getName());
        }
        if (deviceDetailsDTO.getDescription() != null) {
            device.setDescription(deviceDetailsDTO.getDescription());
        }
        if (deviceDetailsDTO.getMaxConsumption() != null) { // <-- adăugat
            device.setMaxConsumption(deviceDetailsDTO.getMaxConsumption());
        }

        Device updatedDevice = deviceRepository.save(device);
        LOGGER.debug("Device with id {} was partially updated", id);
        return DeviceBuilder.toDeviceDetailsDTO(updatedDevice);
    }
    @Transactional
    public void detachDevicesFromUser(UUID userId) {
        List<Device> userDevices = deviceRepository.findByUserId(userId);

        for (Device device : userDevices) {
            device.setUserId(null);
            deviceRepository.save(device);
        }
        LOGGER.debug("{} devices were detached from user {}", userDevices.size(), userId);
    }
    @Transactional
    public void deleteDevicesByUserId(UUID userId) {

        List<Device> userDevices = deviceRepository.findByUserId(userId);
        deviceRepository.deleteAll(userDevices);



        LOGGER.debug("{} devices were PERMANENTLY DELETED for user {}", userDevices.size(), userId);    }
}
