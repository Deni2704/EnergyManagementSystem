package com.example.monitoring.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "synced_devices")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SyncedDevice {
    
    @Id
    private UUID deviceId;
    
    @Column(name = "description")
    private String description;
    
    @Column(name = "address")
    private String address;
    
    @Column(name = "max_hourly_consumption")
    private Double maxHourlyConsumption;
    
    @Column(name = "user_id")
    private UUID userId;
    
    @Column(name = "synced_at")
    private LocalDateTime syncedAt;
}
