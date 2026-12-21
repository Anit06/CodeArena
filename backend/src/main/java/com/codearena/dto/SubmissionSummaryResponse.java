package com.codearena.dto;

import com.codearena.entity.Submission;
import java.time.Instant;

public record SubmissionSummaryResponse(Long id, Long problemId, String problemTitle, String language,
                                        String status, Long executionTimeMs, Integer score, Instant submittedAt) {
    public static SubmissionSummaryResponse from(Submission submission) {
        return new SubmissionSummaryResponse(submission.getId(), submission.getProblem().getId(),
                submission.getProblem().getTitle(), submission.getLanguage(), submission.getStatus(),
                submission.getExecutionTimeMs(), submission.getScore(), submission.getSubmittedAt());
    }
}
