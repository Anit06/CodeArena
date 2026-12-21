package com.codearena.service;

import com.codearena.algorithms.ActivityWindowCalculator;
import com.codearena.algorithms.StatisticsAggregator;
import com.codearena.algorithms.StatisticsSorter;
import com.codearena.dto.AnalyticsOverviewResponse;
import com.codearena.dto.ContestAnalyticsResponse;
import com.codearena.dto.ProblemAnalyticsResponse;
import com.codearena.dto.SubmissionAnalyticsResponse;
import com.codearena.dto.UserAnalyticsResponse;
import com.codearena.entity.SubmissionStatus;
import com.codearena.repository.ContestParticipantRepository;
import com.codearena.repository.ContestRepository;
import com.codearena.repository.ProblemRepository;
import com.codearena.repository.SubmissionRepository;
import com.codearena.repository.UserRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AdminAnalyticsService {
    private static final int TABLE_LIMIT = 10;
    private final UserRepository userRepository;
    private final ProblemRepository problemRepository;
    private final ContestRepository contestRepository;
    private final ContestParticipantRepository participantRepository;
    private final SubmissionRepository submissionRepository;
    private final StatisticsAggregator statisticsAggregator = new StatisticsAggregator();
    private final ActivityWindowCalculator activityWindowCalculator = new ActivityWindowCalculator();

    public AdminAnalyticsService(UserRepository userRepository, ProblemRepository problemRepository,
                                 ContestRepository contestRepository, ContestParticipantRepository participantRepository,
                                 SubmissionRepository submissionRepository) {
        this.userRepository = userRepository;
        this.problemRepository = problemRepository;
        this.contestRepository = contestRepository;
        this.participantRepository = participantRepository;
        this.submissionRepository = submissionRepository;
    }

    @Transactional(readOnly = true)
    public AnalyticsOverviewResponse overview() {
        Map<String, Long> counts = statusCounts();
        long totalSubmissions = submissionRepository.count();
        return new AnalyticsOverviewResponse(userRepository.count(), problemRepository.count(), contestRepository.count(),
                totalSubmissions, counts.get(SubmissionStatus.ACCEPTED.name()),
                counts.get(SubmissionStatus.WRONG_ANSWER.name()), counts.get(SubmissionStatus.COMPILATION_ERROR.name()),
                statisticsAggregator.acceptanceRate(counts.get(SubmissionStatus.ACCEPTED.name()), totalSubmissions));
    }

    @Transactional(readOnly = true)
    public SubmissionAnalyticsResponse submissions(int days) {
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        LocalDate startDate = today.minusDays(days - 1L);
        var start = startDate.atStartOfDay(ZoneOffset.UTC).toInstant();
        var end = today.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();
        Map<LocalDate, Long> dailyCounts = new HashMap<>();
        submissionRepository.findDailyActivity(start, end).forEach(row ->
                dailyCounts.put(LocalDate.parse(row.getActivityDate()), row.getSubmissionCount()));
        List<SubmissionAnalyticsResponse.DailySubmissionCount> daily = activityWindowCalculator
                .calculate(startDate, days, dailyCounts).stream()
                .map(day -> new SubmissionAnalyticsResponse.DailySubmissionCount(day.date(), day.submissionCount(),
                        day.rollingSevenDayCount())).toList();
        List<SubmissionAnalyticsResponse.SubmissionStatusCount> statuses = statisticsAggregator
                .submissionStatuses(statusFacts()).stream()
                .map(row -> new SubmissionAnalyticsResponse.SubmissionStatusCount(row.status(), row.count())).toList();
        return new SubmissionAnalyticsResponse(startDate, today, daily, statuses);
    }

    @Transactional(readOnly = true)
    public ProblemAnalyticsResponse problems() {
        List<ProblemAnalyticsResponse.DifficultyCount> distribution = problemRepository.findDifficultyDistribution().stream()
                .map(row -> new ProblemAnalyticsResponse.DifficultyCount(row.getDifficulty(), row.getProblemCount()))
                .sorted(Comparator.comparing(ProblemAnalyticsResponse.DifficultyCount::difficulty)).toList();
        List<ProblemAnalyticsResponse.ProblemAttempt> attempts = problemRepository
                .findMostAttempted(PageRequest.of(0, TABLE_LIMIT)).stream()
                .map(row -> new ProblemAnalyticsResponse.ProblemAttempt(row.getProblemId(), row.getTitle(), row.getDifficulty(),
                        row.getSubmissionCount(), row.getAcceptedSubmissionCount())).toList();
        attempts = StatisticsSorter.sort(attempts, Comparator
                .comparingLong(ProblemAnalyticsResponse.ProblemAttempt::submissionCount).reversed()
                .thenComparing(ProblemAnalyticsResponse.ProblemAttempt::title, String.CASE_INSENSITIVE_ORDER)
                .thenComparingLong(ProblemAnalyticsResponse.ProblemAttempt::problemId));
        return new ProblemAnalyticsResponse(distribution, attempts);
    }

    @Transactional(readOnly = true)
    public UserAnalyticsResponse users() {
        List<UserAnalyticsResponse.ActiveUser> users = userRepository.findMostActiveUsers(PageRequest.of(0, TABLE_LIMIT)).stream()
                .map(row -> new UserAnalyticsResponse.ActiveUser(row.getUserId(), row.getUsername(), row.getSubmissionCount(),
                        row.getAcceptedSubmissionCount())).toList();
        users = StatisticsSorter.sort(users, Comparator
                .comparingLong(UserAnalyticsResponse.ActiveUser::submissionCount).reversed()
                .thenComparing(UserAnalyticsResponse.ActiveUser::username, String.CASE_INSENSITIVE_ORDER)
                .thenComparingLong(UserAnalyticsResponse.ActiveUser::userId));
        return new UserAnalyticsResponse(users);
    }

    @Transactional(readOnly = true)
    public ContestAnalyticsResponse contests() {
        List<ContestAnalyticsResponse.ContestStat> contests = contestRepository
                .findContestAnalytics(PageRequest.of(0, TABLE_LIMIT)).stream()
                .map(row -> new ContestAnalyticsResponse.ContestStat(row.getContestId(), row.getTitle(),
                        row.getParticipantCount(), row.getSubmissionCount(), row.getAcceptedSubmissionCount())).toList();
        return new ContestAnalyticsResponse(participantRepository.count(), contests);
    }

    private Map<String, Long> statusCounts() {
        Map<String, Long> counts = new HashMap<>();
        statisticsAggregator.submissionStatuses(statusFacts()).forEach(row -> counts.put(row.status(), row.count()));
        return counts;
    }

    private List<StatisticsAggregator.StatusFact> statusFacts() {
        return submissionRepository.findStatusCounts().stream()
                .map(row -> new StatisticsAggregator.StatusFact(row.getStatus(), row.getSubmissionCount())).toList();
    }
}
