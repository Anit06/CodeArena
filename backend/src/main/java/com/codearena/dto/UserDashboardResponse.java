package com.codearena.dto;

import java.util.List;

public record UserDashboardResponse(long totalSubmissions, long acceptedSubmissions, double acceptanceRate,
                                    long problemsSolved, Integer globalRank, long contestParticipationCount,
                                    List<SubmissionSummaryResponse> recentActivity) { }
