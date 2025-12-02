package com.example.monitoring.repositories;

import com.example.monitoring.entities.HourlyEnergyConsumption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface HourlyEnergyRepository extends JpaRepository<HourlyEnergyConsumption, UUID> {
    
    Optional<HourlyEnergyConsumption> findByDeviceIdAndHourTimestamp(UUID deviceId, LocalDateTime hourTimestamp);
    
    List<HourlyEnergyConsumption> findByDeviceIdOrderByHourTimestampDesc(UUID deviceId);
    
    @Query(value = "SELECT * FROM hourly_energy_consumption h WHERE h.device_id = :deviceId " +
           "AND DATE(h.hour_timestamp) = :date ORDER BY h.hour_timestamp ASC", 
           nativeQuery = true)
    List<HourlyEnergyConsumption> findByDeviceIdAndDate(@Param("deviceId") byte[] deviceId, 
                                                         @Param("date") String date);
    
    @Query("SELECT DISTINCT h.deviceId FROM HourlyEnergyConsumption h " +
           "JOIN SyncedDevice d ON h.deviceId = d.deviceId " +
           "WHERE d.userId = :userId")
    List<UUID> findDistinctDeviceIdsByUserId(@Param("userId") UUID userId);

    List<HourlyEnergyConsumption> findByDeviceIdAndHourTimestampBetweenOrderByHourTimestampAsc(
            UUID deviceId,
            LocalDateTime startOfDay,
            LocalDateTime endOfDay);
}
