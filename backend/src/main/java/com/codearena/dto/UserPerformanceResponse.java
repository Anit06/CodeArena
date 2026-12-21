package com.codearena.dto;

import java.util.List;

public record UserPerformanceResponse(long userId, String username, Integer globalRank,
                                      long acceptedSubmissionCount, long solvedProblemCount,
                                      long contestParticipationCount,
                                      List<SubmissionSummaryResponse> recentAcceptedSubmissions) { }
