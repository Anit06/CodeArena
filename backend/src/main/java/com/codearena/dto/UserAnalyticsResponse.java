package com.codearena.dto;

import java.util.List;

public record UserAnalyticsResponse(List<ActiveUser> mostActiveUsers) {
    public record ActiveUser(long userId, String username, long submissionCount, long acceptedSubmissionCount) { }
}
