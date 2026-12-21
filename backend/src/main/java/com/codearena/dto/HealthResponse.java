package com.codearena.dto;

import java.time.Instant;

public record HealthResponse(String application, String status, String database, Instant timestamp) {
}
