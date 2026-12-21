package com.codearena.dto;

import com.codearena.entity.ContestParticipant;
import java.time.Instant;

public record ContestParticipantResponse(Long id, String username, Integer score, Instant joinedAt) {
    public static ContestParticipantResponse from(ContestParticipant participant) {
        return new ContestParticipantResponse(participant.getId(), participant.getUser().getUsername(),
                participant.getScore(), participant.getJoinedAt());
    }
}
