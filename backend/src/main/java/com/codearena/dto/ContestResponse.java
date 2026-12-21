package com.codearena.dto;

import com.codearena.entity.Contest;
import com.codearena.entity.ContestStatus;
import java.time.Instant;
import java.util.List;

public record ContestResponse(Long id, String title, String description, Instant startTime, Instant endTime,
                              Instant registrationDeadline, ContestStatus status, Instant createdAt, Instant updatedAt,
                              List<ContestProblemResponse> problems, long participantCount, boolean registered) {
    public static ContestResponse from(Contest contest, long participantCount, boolean registered, Instant now) {
        return new ContestResponse(contest.getId(), contest.getTitle(), contest.getDescription(),
                contest.getStartTime(), contest.getEndTime(), contest.getRegistrationDeadline() == null
                ? contest.getStartTime() : contest.getRegistrationDeadline(),
                ContestStatus.at(contest.getStartTime(), contest.getEndTime(), now), contest.getCreatedAt(),
                contest.getUpdatedAt() == null ? contest.getCreatedAt() : contest.getUpdatedAt(),
                contest.getProblems().stream().map(ContestProblemResponse::from).toList(),
                participantCount, registered);
    }
}
