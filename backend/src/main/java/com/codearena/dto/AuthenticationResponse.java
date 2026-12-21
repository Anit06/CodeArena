package com.codearena.dto;

public record AuthenticationResponse(String accessToken, String tokenType, long expiresIn, UserResponse user) { }
