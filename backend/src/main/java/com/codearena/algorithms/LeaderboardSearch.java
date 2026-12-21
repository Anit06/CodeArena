package com.codearena.algorithms;

import com.codearena.dto.LeaderboardEntry;
import java.util.ArrayList;
import java.util.List;

/** Linear case-insensitive username search: O(n * m) time for n names of length m; O(r) output space. */
public final class LeaderboardSearch {
    private LeaderboardSearch() { }
    public static List<LeaderboardEntry> byUsername(List<LeaderboardEntry> entries, String query) {
        if (query == null || query.isBlank()) return new ArrayList<>(entries);
        String needle = query.trim().toLowerCase(java.util.Locale.ROOT);
        List<LeaderboardEntry> matches = new ArrayList<>();
        for (LeaderboardEntry entry : entries) {
            if (entry.username().toLowerCase(java.util.Locale.ROOT).contains(needle)) matches.add(entry);
        }
        return matches;
    }
}
