package com.codearena.service;

import com.codearena.algorithms.LeaderboardHeap;
import com.codearena.algorithms.LeaderboardScoreAggregator;
import com.codearena.algorithms.LeaderboardSearch;
import com.codearena.algorithms.LeaderboardSorter;
import com.codearena.algorithms.UserRankLookup;
import com.codearena.dto.LeaderboardEntry;
import com.codearena.dto.LeaderboardPageResponse;
import com.codearena.dto.SubmissionSummaryResponse;
import com.codearena.dto.UserPerformanceResponse;
import com.codearena.entity.Contest;
import com.codearena.entity.User;
import com.codearena.exception.ResourceNotFoundException;
import com.codearena.repository.ContestParticipantRepository;
import com.codearena.repository.ContestRepository;
import com.codearena.repository.SubmissionRepository;
import com.codearena.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.PageRequest;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class LeaderboardService {
    private final SubmissionRepository submissionRepository;
    private final ContestRepository contestRepository;
    private final ContestParticipantRepository participantRepository;
    private final UserRepository userRepository;
    private final LeaderboardScoreAggregator aggregator = new LeaderboardScoreAggregator();

    public LeaderboardService(SubmissionRepository submissionRepository, ContestRepository contestRepository,
                              ContestParticipantRepository participantRepository, UserRepository userRepository) {
        this.submissionRepository = submissionRepository;
        this.contestRepository = contestRepository;
        this.participantRepository = participantRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public LeaderboardPageResponse global(int page, int size, String search) {
        List<LeaderboardEntry> ranked = rank(aggregator.aggregate(acceptedFacts(submissionRepository.findAcceptedSubmissionFacts())));
        return page(LeaderboardSearch.byUsername(ranked, search), page, size);
    }

    @Transactional(readOnly = true)
    public List<LeaderboardEntry> globalTop(int limit) {
        List<LeaderboardEntry> scores = aggregator.aggregate(acceptedFacts(submissionRepository.findAcceptedSubmissionFacts()));
        return rank(LeaderboardHeap.topK(scores, limit));
    }

    @Transactional(readOnly = true)
    public LeaderboardPageResponse contest(long contestId, int page, int size, String search) {
        Contest contest = contestRepository.findById(contestId)
                .orElseThrow(() -> new ResourceNotFoundException("Contest " + contestId + " was not found"));
        List<LeaderboardScoreAggregator.UserSeed> participants = participantRepository
                .findLeaderboardUsersByContestId(contestId).stream()
                .map(user -> new LeaderboardScoreAggregator.UserSeed(user.getUserId(), user.getUsername())).toList();
        List<Long> userIds = participants.stream().map(LeaderboardScoreAggregator.UserSeed::userId).toList();
        List<Long> problemIds = contest.getProblems().stream().map(problem -> problem.getId()).toList();
        List<LeaderboardScoreAggregator.SubmissionFact> facts = userIds.isEmpty() || problemIds.isEmpty()
                ? List.of()
                : acceptedFacts(submissionRepository.findAcceptedSubmissionFactsForUsersAndProblems(
                        contestId, userIds, problemIds));
        List<LeaderboardEntry> ranked = rank(aggregator.aggregate(facts, participants));
        return page(LeaderboardSearch.byUsername(ranked, search), page, size);
    }

    @Transactional(readOnly = true)
    public UserPerformanceResponse performance(long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User " + userId + " was not found"));
        List<LeaderboardEntry> global = rank(aggregator.aggregate(acceptedFacts(submissionRepository.findAcceptedSubmissionFacts())));
        List<LeaderboardEntry> byUserId = new ArrayList<>(global);
        byUserId.sort(Comparator.comparingLong(LeaderboardEntry::userId));
        var score = UserRankLookup.findByUserId(byUserId, userId);
        List<SubmissionSummaryResponse> recent = submissionRepository
                .findRecentAcceptedHistoryByUserId(userId, PageRequest.of(0, 5)).stream()
                .map(view -> new SubmissionSummaryResponse(view.getId(), view.getProblemId(), view.getProblemTitle(),
                        view.getLanguage(), view.getStatus(), view.getExecutionTimeMs(), view.getScore(), view.getSubmittedAt()))
                .toList();
        return new UserPerformanceResponse(userId, user.getUsername(), score.map(LeaderboardEntry::rank).orElse(null),
                score.map(LeaderboardEntry::acceptedSubmissionCount).orElse(0L), score.map(LeaderboardEntry::solvedProblemCount).orElse(0L),
                participantRepository.countByUser_Id(userId), recent);
    }

    private List<LeaderboardScoreAggregator.SubmissionFact> acceptedFacts(
            List<SubmissionRepository.LeaderboardSubmissionView> views) {
        return views.stream().map(view -> new LeaderboardScoreAggregator.SubmissionFact(
                view.getUserId(), view.getUsername(), view.getProblemId())).toList();
    }

    private List<LeaderboardEntry> rank(List<LeaderboardEntry> entries) {
        List<LeaderboardEntry> sorted = LeaderboardSorter.sort(entries);
        List<LeaderboardEntry> ranked = new ArrayList<>(sorted.size());
        for (int index = 0; index < sorted.size(); index++) {
            LeaderboardEntry entry = sorted.get(index);
            ranked.add(new LeaderboardEntry(entry.userId(), entry.username(), index + 1,
                    entry.acceptedSubmissionCount(), entry.solvedProblemCount()));
        }
        return ranked;
    }

    private LeaderboardPageResponse page(List<LeaderboardEntry> entries, int page, int size) {
        long start = (long) page * size;
        int from = (int) Math.min(start, entries.size());
        int to = Math.min(from + size, entries.size());
        int totalPages = entries.isEmpty() ? 0 : (int) ((entries.size() + (long) size - 1) / size);
        return new LeaderboardPageResponse(entries.subList(from, to), page, size, entries.size(), totalPages);
    }
}
