package com.codearena.dto;

public record LeaderboardEntry(long userId, String username, int rank,
                               long acceptedSubmissionCount, long solvedProblemCount) { }
