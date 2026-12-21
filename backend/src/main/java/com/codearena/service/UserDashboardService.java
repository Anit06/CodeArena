package com.codearena.service;

import com.codearena.algorithms.StatisticsAggregator;
import com.codearena.dto.SubmissionSummaryResponse;
import com.codearena.dto.UserDashboardResponse;
import com.codearena.dto.UserPerformanceResponse;
import com.codearena.entity.SubmissionStatus;
import com.codearena.repository.SubmissionRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserDashboardService {
    private final SubmissionRepository submissionRepository;
    private final LeaderboardService leaderboardService;
    private final StatisticsAggregator statisticsAggregator = new StatisticsAggregator();

    public UserDashboardService(SubmissionRepository submissionRepository, LeaderboardService leaderboardService) {
        this.submissionRepository = submissionRepository;
        this.leaderboardService = leaderboardService;
    }

    @Transactional(readOnly = true)
    public UserDashboardResponse currentUser(long userId) {
        long total = submissionRepository.countByUser_Id(userId);
        long accepted = submissionRepository.countByUser_IdAndStatus(userId, SubmissionStatus.ACCEPTED.name());
        UserPerformanceResponse performance = leaderboardService.performance(userId);
        List<SubmissionSummaryResponse> recent = submissionRepository.findRecentHistoryByUserId(userId, PageRequest.of(0, 10))
                .stream().map(row -> new SubmissionSummaryResponse(row.getId(), row.getProblemId(), row.getProblemTitle(),
                        row.getLanguage(), row.getStatus(), row.getExecutionTimeMs(), row.getScore(), row.getSubmittedAt())).toList();
        return new UserDashboardResponse(total, accepted, statisticsAggregator.acceptanceRate(accepted, total),
                performance.solvedProblemCount(), performance.globalRank(), performance.contestParticipationCount(), recent);
    }
}
