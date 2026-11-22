package com.afridi.blooddonorfinder.dtos.response;

import com.afridi.blooddonorfinder.enums.Role;
import com.afridi.blooddonorfinder.enums.UserStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record UserProfileResponse(
        UUID id,
        String name,
        String email,
        String phone,
        Role role,
        UserStatus status,
        LocalDateTime createdAt
) {
}