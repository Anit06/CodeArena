package com.codearena.service;

import com.codearena.dto.HealthResponse;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.sql.Connection;
import java.time.Instant;

@Service
public class HealthService {

    private final DataSource dataSource;

    public HealthService(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public HealthResponse getHealth() {
        try (Connection connection = dataSource.getConnection()) {
            boolean connected = connection.isValid(2);
            return new HealthResponse("CodeArena API", connected ? "UP" : "DOWN",
                    connected ? "UP" : "DOWN", Instant.now());
        } catch (Exception exception) {
            return new HealthResponse("CodeArena API", "UP", "DOWN", Instant.now());
        }
    }
}
