package com.example.monitoring.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "synced_users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SyncedUser {
    
    @Id
    private UUID userId;
    
    @Column(name = "name")
    private String name;
    
    @Column(name = "email")
    private String email;
    
    @Column(name = "synced_at")
    private LocalDateTime syncedAt;
}
