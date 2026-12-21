package com.codearena.dto;

import com.codearena.entity.Submission;
import java.time.Instant;

public record SubmissionResponse(Long id, Long problemId, String problemTitle, String sourceCode,
                                 String language, String status, Long executionTimeMs, Integer score,
                                 Instant submittedAt, EvaluationResult result) {
    public static SubmissionResponse from(Submission submission, EvaluationResult result) {
        return new SubmissionResponse(submission.getId(), submission.getProblem().getId(),
                submission.getProblem().getTitle(), submission.getSourceCode(), submission.getLanguage(),
                submission.getStatus(), submission.getExecutionTimeMs(), submission.getScore(),
                submission.getSubmittedAt(), result);
    }
}
