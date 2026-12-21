package com.codearena.dto;

import com.codearena.entity.SubmissionStatus;
import java.util.List;

public record EvaluationResult(SubmissionStatus status, int score, long executionTimeMs,
                               String evaluationMode, String message, List<TestCaseResult> testCases) { }
