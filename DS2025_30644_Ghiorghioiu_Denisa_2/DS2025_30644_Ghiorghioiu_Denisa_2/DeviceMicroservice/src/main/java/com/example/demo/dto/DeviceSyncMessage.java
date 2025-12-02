package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeviceSyncMessage {
    private UUID deviceId;
    private String description;
    private Double maxHourlyConsumption;
    private UUID userId;
    private String eventType;
}
