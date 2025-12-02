package com.example.monitoring.repositories;

import com.example.monitoring.entities.SyncedUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface SyncedUserRepository extends JpaRepository<SyncedUser, UUID> {
}
