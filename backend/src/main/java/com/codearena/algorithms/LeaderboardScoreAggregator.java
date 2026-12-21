package com.codearena.algorithms;

import com.codearena.dto.LeaderboardEntry;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** HashMap aggregation over accepted-submission facts: expected O(n) time and O(u + p) space. */
public final class LeaderboardScoreAggregator {
    public record SubmissionFact(long userId, String username, long problemId) { }
    public record UserSeed(long userId, String username) { }
    private static final class Score {
        private final String username;
        private long acceptedCount;
        private final Set<Long> solvedProblemIds = new HashSet<>();
        private Score(String username) { this.username = username; }
    }

    public List<LeaderboardEntry> aggregate(List<SubmissionFact> facts) {
        return aggregate(facts, List.of());
    }

    /** Seeds contest participants so registered users with no accepted work still appear. */
    public List<LeaderboardEntry> aggregate(List<SubmissionFact> facts, List<UserSeed> participants) {
        Map<Long, Score> scores = new HashMap<>();
        for (UserSeed participant : participants) scores.put(participant.userId(), new Score(participant.username()));
        for (SubmissionFact fact : facts) {
            Score score = scores.computeIfAbsent(fact.userId(), ignored -> new Score(fact.username()));
            score.acceptedCount++;
            score.solvedProblemIds.add(fact.problemId());
        }
        List<LeaderboardEntry> result = new ArrayList<>(scores.size());
        scores.forEach((userId, score) -> result.add(new LeaderboardEntry(userId, score.username, 0,
                score.acceptedCount, score.solvedProblemIds.size())));
        return result;
    }
}
