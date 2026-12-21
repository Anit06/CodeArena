package com.codearena.dto;

public record AnalyticsOverviewResponse(long totalUsers, long totalProblems, long totalContests,
                                        long totalSubmissions, long acceptedSubmissions,
                                        long wrongAnswers, long compilationErrors, double acceptanceRate) { }
