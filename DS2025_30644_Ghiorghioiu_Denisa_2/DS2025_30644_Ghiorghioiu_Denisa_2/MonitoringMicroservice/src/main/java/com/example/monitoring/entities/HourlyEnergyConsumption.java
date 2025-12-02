package com.example.monitoring.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "hourly_energy_consumption")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class HourlyEnergyConsumption {
    
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;
    
    @Column(nullable = false)
    private UUID deviceId;
    
    @Column(nullable = false)
    private LocalDateTime hourTimestamp;
    
    @Column(nullable = false)
    private Double totalConsumption;
    
    @Column(nullable = false)
    private Integer measurementCount;
    
    @Column(nullable = false)
    private LocalDateTime calculatedAt;
}
