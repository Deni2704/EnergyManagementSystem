package com.example.demo.dtos.builders;

import com.example.demo.dtos.DeviceDTO;
import com.example.demo.dtos.DeviceDetailsDTO;
import com.example.demo.entities.Device;

public class DeviceBuilder {

    private DeviceBuilder() {
        // private constructor to prevent instantiation
    }

    // Conversie Device → DeviceDTO
    public static DeviceDTO toDeviceDTO(Device device) {
        if (device == null) return null;

        return new DeviceDTO(
                device.getId(),
                device.getDeviceName(),
                device.getDescription(),
                device.getUserId(),
                device.getMaxConsumption() // <-- adăugat
        );
    }

    // Conversie Device → DeviceDetailsDTO
    public static DeviceDetailsDTO toDeviceDetailsDTO(Device device) {
        if (device == null) return null;

        return new DeviceDetailsDTO(
                device.getId(),
                device.getDeviceName(),
                device.getDescription(),
                device.getUserId(),
                device.getMaxConsumption() // <-- adăugat
        );
    }

    // Conversie DeviceDetailsDTO → Device
    public static Device toEntity(DeviceDetailsDTO deviceDetailsDTO) {
        if (deviceDetailsDTO == null) return null;

        Device device = new Device();
        device.setId(deviceDetailsDTO.getId()); // optional, doar daca se updateaza
        device.setDeviceName(deviceDetailsDTO.getName());
        device.setDescription(deviceDetailsDTO.getDescription());
        device.setUserId(deviceDetailsDTO.getUserId());
        device.setMaxConsumption(deviceDetailsDTO.getMaxConsumption()); // <-- adăugat

        return device;
    }
}
