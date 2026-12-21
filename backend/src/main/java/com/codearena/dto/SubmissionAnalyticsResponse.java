package com.codearena.dto;

import java.time.LocalDate;
import java.util.List;

public record SubmissionAnalyticsResponse(LocalDate startDate, LocalDate endDate,
                                          List<DailySubmissionCount> dailyCounts,
                                          List<SubmissionStatusCount> statusDistribution) {
    public record DailySubmissionCount(LocalDate date, long submissionCount, long rollingSevenDayCount) { }
    public record SubmissionStatusCount(String status, long count) { }
}
