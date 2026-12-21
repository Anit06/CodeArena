package com.codearena.algorithms;

import com.codearena.dto.LeaderboardEntry;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class LeaderboardAlgorithmsTest {
    @Test
    void aggregatesAcceptedAttemptsAndUniqueProblemsSeparately() {
        var scores = new LeaderboardScoreAggregator().aggregate(List.of(
                new LeaderboardScoreAggregator.SubmissionFact(1, "coder", 10),
                new LeaderboardScoreAggregator.SubmissionFact(1, "coder", 10),
                new LeaderboardScoreAggregator.SubmissionFact(1, "coder", 11)));
        assertEquals(1, scores.size());
        assertEquals(3, scores.getFirst().acceptedSubmissionCount());
        assertEquals(2, scores.getFirst().solvedProblemCount());
        assertTrue(new LeaderboardScoreAggregator().aggregate(List.of()).isEmpty());
    }

    @Test
    void seedsZeroScoreParticipantsAndSortsWithDeterministicTieBreaks() {
        var scores = new LeaderboardScoreAggregator().aggregate(
                List.of(new LeaderboardScoreAggregator.SubmissionFact(2, "beta", 10),
                        new LeaderboardScoreAggregator.SubmissionFact(1, "alpha", 11)),
                List.of(new LeaderboardScoreAggregator.UserSeed(2, "beta"),
                        new LeaderboardScoreAggregator.UserSeed(1, "alpha")));
        var ranked = LeaderboardSorter.sort(scores);
        assertEquals(List.of("alpha", "beta"), ranked.stream().map(LeaderboardEntry::username).toList());
        assertEquals(1, ranked.getFirst().acceptedSubmissionCount());
        assertEquals(1, ranked.getFirst().solvedProblemCount());
    }

    @Test
    void heapReturnsTopKInRankingOrder() {
        var values = List.of(new LeaderboardEntry(1, "one", 0, 10, 1),
                new LeaderboardEntry(2, "two", 0, 1, 2),
                new LeaderboardEntry(3, "three", 0, 2, 2));
        var top = LeaderboardHeap.topK(values, 2);
        assertEquals(List.of("three", "two"), top.stream().map(LeaderboardEntry::username).toList());
    }

    @Test
    void mergeSortIsStableWhenComparatorKeysMatch() {
        LeaderboardEntry first = new LeaderboardEntry(7, "same", 0, 1, 1);
        LeaderboardEntry second = new LeaderboardEntry(7, "same", 0, 1, 1);
        List<LeaderboardEntry> sorted = LeaderboardSorter.sort(List.of(first, second));
        assertSame(first, sorted.get(0));
        assertSame(second, sorted.get(1));
    }

    @Test
    void usernameSearchIsCaseInsensitiveAndRankLookupRequiresUserIdOrder() {
        List<LeaderboardEntry> ranked = List.of(new LeaderboardEntry(10, "Zed", 1, 2, 2),
                new LeaderboardEntry(20, "Alice", 2, 1, 1));
        assertEquals("Alice", LeaderboardSearch.byUsername(ranked, "ali").getFirst().username());
        List<LeaderboardEntry> byId = List.of(ranked.get(0), ranked.get(1));
        assertEquals(1, UserRankLookup.rankByUserId(byId, 10).orElseThrow());
        assertTrue(UserRankLookup.rankByUserId(byId, 99).isEmpty());
    }
}
