package com.example.monitoring.controllers;

import com.example.monitoring.entities.HourlyEnergyConsumption;
import com.example.monitoring.repositories.HourlyEnergyRepository;
import com.example.monitoring.services.EnergyAggregationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/monitoring")
@RequiredArgsConstructor
public class MonitoringController {

    private final HourlyEnergyRepository hourlyEnergyRepository;
    private final EnergyAggregationService energyAggregationService;

    @GetMapping("/device/{deviceId}/hourly")
    public ResponseEntity<List<HourlyEnergyConsumption>> getHourlyConsumption(
            @PathVariable UUID deviceId) {
        List<HourlyEnergyConsumption> data = hourlyEnergyRepository
                .findByDeviceIdOrderByHourTimestampDesc(deviceId);
        return ResponseEntity.ok(data);
    }

   @GetMapping("/all")
    public ResponseEntity<List<HourlyEnergyConsumption>> getAllHourlyData() {
        return ResponseEntity.ok(hourlyEnergyRepository.findAll());
    }
    

  @GetMapping("/devices/{deviceId}/daily")
  public ResponseEntity<List<HourlyEnergyConsumption>> getDailyConsumption(
          @PathVariable UUID deviceId,
          @RequestParam String date) {


      LocalDate queryDate = LocalDate.parse(date, DateTimeFormatter.ISO_LOCAL_DATE);

      LocalDateTime startOfDay = queryDate.atStartOfDay();
      LocalDateTime endOfDay = queryDate.plusDays(1).atStartOfDay();

      List<HourlyEnergyConsumption> data = hourlyEnergyRepository
              .findByDeviceIdAndHourTimestampBetweenOrderByHourTimestampAsc(
                      deviceId,
                      startOfDay,
                      endOfDay);

      return ResponseEntity.ok(data);
  }
    
    private byte[] uuidToBytes(UUID uuid) {
        java.nio.ByteBuffer bb = java.nio.ByteBuffer.wrap(new byte[16]);
        bb.putLong(uuid.getMostSignificantBits());
        bb.putLong(uuid.getLeastSignificantBits());
        return bb.array();
    }
    
    @GetMapping("/user/devices")
    public ResponseEntity<List<UUID>> getUserDevices(@RequestHeader("X-User-ID") String userId) {
        List<UUID> deviceIds = hourlyEnergyRepository.findDistinctDeviceIdsByUserId(UUID.fromString(userId));
        return ResponseEntity.ok(deviceIds);
    }
    
    @PostMapping("/aggregate/force")
    public ResponseEntity<String> forceAggregation() {
        energyAggregationService.aggregateHourlyData();
        return ResponseEntity.ok("Aggregation triggered successfully");
    }
}
