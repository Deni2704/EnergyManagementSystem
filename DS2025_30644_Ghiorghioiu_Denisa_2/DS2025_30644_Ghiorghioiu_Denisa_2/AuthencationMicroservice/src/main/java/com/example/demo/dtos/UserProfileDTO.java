package com.example.demo.dtos;

import java.util.UUID;

public record UserProfileDTO(UUID id,String name, String address, Integer age) {}

