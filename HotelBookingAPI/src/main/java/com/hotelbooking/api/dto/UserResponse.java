package com.hotelbooking.api.dto;

import com.hotelbooking.api.enums.Role;
import java.time.Instant;

public record UserResponse(Long id, String name, String email, String phoneNumber, Role role,
                           Instant createdAt) {}
