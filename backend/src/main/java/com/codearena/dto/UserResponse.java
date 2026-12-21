package com.codearena.dto;

import com.codearena.entity.User;
import com.codearena.entity.UserRole;
import java.time.Instant;

public record UserResponse(Long id, String username, String email, UserRole role, Instant createdAt) {
    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getUsername(), user.getEmail(), user.getRole(), user.getCreatedAt());
    }
}
