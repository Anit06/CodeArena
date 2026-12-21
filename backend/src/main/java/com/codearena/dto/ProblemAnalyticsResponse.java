package com.codearena.dto;

import java.util.List;

public record ProblemAnalyticsResponse(List<DifficultyCount> difficultyDistribution,
                                       List<ProblemAttempt> mostAttemptedProblems) {
    public record DifficultyCount(String difficulty, long problemCount) { }
    public record ProblemAttempt(long problemId, String title, String difficulty,
                                 long submissionCount, long acceptedSubmissionCount) { }
}
