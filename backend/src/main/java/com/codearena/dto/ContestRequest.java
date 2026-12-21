package com.codearena.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;

public record ContestRequest(
        @NotBlank @Size(max = 160) String title,
        @NotBlank @Size(max = 20_000) String description,
        @NotNull Instant startTime,
        @NotNull Instant endTime,
        @NotNull Instant registrationDeadline
) {
    @AssertTrue(message = "End time must be after start time and registration deadline must not be after start time")
    public boolean isDateRangeValid() {
        return startTime != null && endTime != null && registrationDeadline != null
                && endTime.isAfter(startTime) && !registrationDeadline.isAfter(startTime);
    }
}
