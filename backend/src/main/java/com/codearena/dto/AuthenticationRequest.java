package com.codearena.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record AuthenticationRequest(
        @NotBlank @Email(message = "Enter a valid email address") String email,
        @NotBlank String password
) { }
