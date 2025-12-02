package com.example.monitoring.services;

import com.example.monitoring.entities.DeviceMeasurement;
import com.example.monitoring.entities.HourlyEnergyConsumption;
import com.example.monitoring.repositories.DeviceMeasurementRepository;
import com.example.monitoring.repositories.HourlyEnergyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class EnergyAggregationService {

    private final DeviceMeasurementRepository measurementRepository;
    private final HourlyEnergyRepository hourlyEnergyRepository;

    @Transactional
    public void aggregateHourlyData(UUID deviceId, LocalDateTime measurementTime) {
        LocalDateTime hourStart = measurementTime.truncatedTo(ChronoUnit.HOURS);
        LocalDateTime hourEnd = hourStart.plusHours(1);

        log.info("Aggregating data for device {} for hour starting at {}", deviceId, hourStart);

        List<DeviceMeasurement> measurements = measurementRepository
                .findByDeviceIdAndTimestampBetween(deviceId, hourStart, hourEnd);

        if (measurements.isEmpty()) {
            log.warn("No measurements found for aggregation");
            return;
        }

        double averageConsumption = measurements.stream()
                .mapToDouble(DeviceMeasurement::getMeasurementValue)
                .average()
                .orElse(0.0);

        HourlyEnergyConsumption hourlyRecord = hourlyEnergyRepository
                .findByDeviceIdAndHourTimestamp(deviceId, hourStart)
                .orElse(new HourlyEnergyConsumption());

        hourlyRecord.setDeviceId(deviceId);
        hourlyRecord.setHourTimestamp(hourStart);
        hourlyRecord.setTotalConsumption(averageConsumption);
        hourlyRecord.setMeasurementCount(measurements.size());
        hourlyRecord.setCalculatedAt(LocalDateTime.now());

        hourlyEnergyRepository.save(hourlyRecord);
        
        log.info("Hourly aggregation complete: {} kWh (avg) from {} measurements",
                 averageConsumption, measurements.size());
    }

    @Transactional
    public void aggregateHourlyData() {
        log.info("Manual aggregation triggered - processing all devices");
        
        List<UUID> deviceIds = measurementRepository.findAll().stream()
                .map(DeviceMeasurement::getDeviceId)
                .distinct()
                .toList();
        
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime currentHourStart = now.truncatedTo(ChronoUnit.HOURS);
        
        for (UUID deviceId : deviceIds) {
            try {
                aggregateHourlyData(deviceId, currentHourStart);
            } catch (Exception e) {
                log.error("Error aggregating data for device {}: {}", deviceId, e.getMessage());
            }
        }
        
        log.info("Manual aggregation complete for {} devices", deviceIds.size());
    }
}
