package com.example.demo.entities;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.type.SqlTypes;

import java.io.Serializable;
import java.util.UUID;

@Entity
public class Device implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue
    @UuidGenerator
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "device_name", nullable = false)
    private String deviceName;

    @Column(name = "description")
    private String description;

    @Column(name = "max_consumption") // consum maxim
    private Double maxConsumption;

    public Device() {
    }

    public Device(UUID id, UUID userId, String deviceName, String description, Double maxConsumption) {
        this.id = id;
        this.userId = userId;
        this.deviceName = deviceName;
        this.description = description;
        this.maxConsumption = maxConsumption;
    }

    public Device(String deviceName, Double maxConsumption) {
        this.deviceName = deviceName;
        this.maxConsumption = maxConsumption;
    }

    // Getters & Setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public String getDeviceName() {
        return deviceName;
    }

    public void setDeviceName(String deviceName) {
        this.deviceName = deviceName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Double getMaxConsumption() {
        return maxConsumption;
    }

    public void setMaxConsumption(Double maxConsumption) {
        this.maxConsumption = maxConsumption;
    }

    @Override
    public String toString() {
        return "Device{" +
                "id=" + id +
                ", userId=" + userId +
                ", deviceName='" + deviceName + '\'' +
                ", description='" + description + '\'' +
                ", maxConsumption=" + maxConsumption +
                '}';
    }
}
