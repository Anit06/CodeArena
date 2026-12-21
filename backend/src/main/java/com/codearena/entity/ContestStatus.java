package com.codearena.entity;

import java.time.Instant;

public enum ContestStatus {
    UPCOMING,
    ACTIVE,
    COMPLETED;

    public static ContestStatus at(Instant start, Instant end, Instant now) {
        if (now.isBefore(start)) return UPCOMING;
        if (now.isBefore(end)) return ACTIVE;
        return COMPLETED;
    }
}
