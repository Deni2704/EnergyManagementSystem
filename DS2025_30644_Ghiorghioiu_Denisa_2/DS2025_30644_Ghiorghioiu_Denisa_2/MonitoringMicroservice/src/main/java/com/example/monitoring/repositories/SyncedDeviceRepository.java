package com.example.monitoring.repositories;

import com.example.monitoring.entities.SyncedDevice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface SyncedDeviceRepository extends JpaRepository<SyncedDevice, UUID> {
}
