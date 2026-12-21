package com.codearena;

import com.codearena.repository.ContestParticipantRepository;
import com.codearena.repository.ContestRepository;
import com.codearena.repository.ProblemRepository;
import com.codearena.repository.SubmissionRepository;
import com.codearena.repository.UserRepository;
import com.codearena.service.AdminAnalyticsService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AdminAnalyticsServiceTest {
    @Test
    void emptyDatabaseReturnsZeroOverviewAndEmptyCharts() {
        UserRepository users = mock(UserRepository.class);
        ProblemRepository problems = mock(ProblemRepository.class);
        ContestRepository contests = mock(ContestRepository.class);
        ContestParticipantRepository participants = mock(ContestParticipantRepository.class);
        SubmissionRepository submissions = mock(SubmissionRepository.class);
        when(users.count()).thenReturn(0L);
        when(problems.count()).thenReturn(0L);
        when(contests.count()).thenReturn(0L);
        when(participants.count()).thenReturn(0L);
        when(submissions.count()).thenReturn(0L);
        when(submissions.findStatusCounts()).thenReturn(List.of());
        when(submissions.findDailyActivity(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any()))
                .thenReturn(List.of());
        when(problems.findDifficultyDistribution()).thenReturn(List.of());
        when(problems.findMostAttempted(org.mockito.ArgumentMatchers.any())).thenReturn(List.of());
        when(users.findMostActiveUsers(org.mockito.ArgumentMatchers.any())).thenReturn(List.of());
        when(contests.findContestAnalytics(org.mockito.ArgumentMatchers.any())).thenReturn(List.of());

        AdminAnalyticsService service = new AdminAnalyticsService(users, problems, contests, participants, submissions);
        var overview = service.overview();
        assertEquals(0, overview.totalUsers());
        assertEquals(0, overview.totalProblems());
        assertEquals(0, overview.totalContests());
        assertEquals(0, overview.totalSubmissions());
        assertEquals(0, overview.acceptanceRate());
        assertEquals(30, service.submissions(30).dailyCounts().size());
        assertEquals(0, service.submissions(30).statusDistribution().stream().mapToLong(row -> row.count()).sum());
        assertEquals(0, service.problems().difficultyDistribution().size());
        assertEquals(0, service.problems().mostAttemptedProblems().size());
        assertEquals(0, service.users().mostActiveUsers().size());
        assertEquals(0, service.contests().contests().size());
    }
}
