package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserSyncMessage {
    private UUID userId;
    private String name;
    private String email;
    private String eventType; // "USER_CREATED", "USER_UPDATED", "USER_DELETED"
}
