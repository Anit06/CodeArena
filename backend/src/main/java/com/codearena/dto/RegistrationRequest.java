package com.codearena.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegistrationRequest(
        @NotBlank @Size(min = 3, max = 80, message = "Username must be between 3 and 80 characters") String username,
        @NotBlank @Email(message = "Enter a valid email address") @Size(max = 254) String email,
        @NotBlank @Size(min = 8, max = 72, message = "Password must be between 8 and 72 characters") String password
) { }
