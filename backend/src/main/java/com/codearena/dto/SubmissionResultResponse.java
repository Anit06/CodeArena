package com.codearena.dto;

import java.time.Instant;

public record SubmissionResultResponse(Long submissionId, String status, Integer score, Long executionTimeMs,
                                       Instant submittedAt, EvaluationResult result) { }
