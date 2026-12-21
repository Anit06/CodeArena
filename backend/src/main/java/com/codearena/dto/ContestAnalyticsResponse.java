package com.codearena.dto;

import java.util.List;

public record ContestAnalyticsResponse(long totalContestParticipants, List<ContestStat> contests) {
    public record ContestStat(long contestId, String title, long participantCount,
                              long submissionCount, long acceptedSubmissionCount) { }
}
