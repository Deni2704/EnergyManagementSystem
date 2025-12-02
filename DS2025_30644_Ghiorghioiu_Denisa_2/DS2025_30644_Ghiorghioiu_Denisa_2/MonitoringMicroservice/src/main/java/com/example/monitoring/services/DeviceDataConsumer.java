package com.example.monitoring.services;

import com.example.monitoring.dtos.DeviceDataMessage;
import com.example.monitoring.entities.DeviceMeasurement;
import com.example.monitoring.repositories.DeviceMeasurementRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class DeviceDataConsumer {

    private final DeviceMeasurementRepository measurementRepository;
    private final EnergyAggregationService aggregationService;

    @RabbitListener(queues = "${rabbitmq.queue.device-data}")
    public void consumeDeviceData(DeviceDataMessage message) {
        log.info("Received device data: deviceId={}, value={}, timestamp={}",
                 message.getDeviceId(), message.getMeasurementValue(), message.getTimestamp());

        try {
            DeviceMeasurement measurement = new DeviceMeasurement();
            measurement.setDeviceId(message.getDeviceId());
            measurement.setTimestamp(message.getTimestamp());
            measurement.setMeasurementValue(message.getMeasurementValue());
            measurement.setReceivedAt(LocalDateTime.now());
            
            measurementRepository.save(measurement);
            log.info("Measurement saved: {}", measurement.getId());

            aggregationService.aggregateHourlyData(message.getDeviceId(), message.getTimestamp());

        } catch (Exception e) {
            log.error("Error processing device data: {}", e.getMessage(), e);
        }
    }
}
