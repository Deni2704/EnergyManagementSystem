package com.example.monitoring.repositories;

import com.example.monitoring.entities.DeviceMeasurement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface DeviceMeasurementRepository extends JpaRepository<DeviceMeasurement, UUID> {
    
    @Query("SELECT dm FROM DeviceMeasurement dm WHERE dm.deviceId = :deviceId " +
           "AND dm.timestamp >= :startTime AND dm.timestamp < :endTime")
    List<DeviceMeasurement> findByDeviceIdAndTimestampBetween(
            UUID deviceId, LocalDateTime startTime, LocalDateTime endTime);
}
