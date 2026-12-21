package com.codearena.algorithms;

import com.codearena.dto.LeaderboardEntry;
import java.util.List;
import java.util.OptionalInt;
import java.util.Optional;

/** Binary search by user ID in a leaderboard sorted by user ID; O(log n) time, O(1) space. */
public final class UserRankLookup {
    private UserRankLookup() { }
    public static OptionalInt rankByUserId(List<LeaderboardEntry> entriesSortedByUserId, long userId) {
        Optional<LeaderboardEntry> found = findByUserId(entriesSortedByUserId, userId);
        return found.isPresent() ? OptionalInt.of(found.get().rank()) : OptionalInt.empty();
    }
    public static Optional<LeaderboardEntry> findByUserId(List<LeaderboardEntry> entriesSortedByUserId, long userId) {
        int low = 0, high = entriesSortedByUserId.size() - 1;
        while (low <= high) {
            int middle = low + (high - low) / 2;
            long foundId = entriesSortedByUserId.get(middle).userId();
            if (foundId == userId) return Optional.of(entriesSortedByUserId.get(middle));
            if (foundId < userId) low = middle + 1;
            else high = middle - 1;
        }
        return Optional.empty();
    }
}
