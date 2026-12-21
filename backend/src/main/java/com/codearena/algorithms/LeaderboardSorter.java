package com.codearena.algorithms;

import com.codearena.dto.LeaderboardEntry;
import java.util.ArrayList;
import java.util.List;

/** Stable merge sort by solved count, accepted count, then alphabetical username: O(n log n) time, O(n) auxiliary space. */
public final class LeaderboardSorter {
    private LeaderboardSorter() { }
    public static int compare(LeaderboardEntry first, LeaderboardEntry second) {
        int order = Long.compare(second.solvedProblemCount(), first.solvedProblemCount());
        if (order != 0) return order;
        order = Long.compare(second.acceptedSubmissionCount(), first.acceptedSubmissionCount());
        if (order != 0) return order;
        order = String.CASE_INSENSITIVE_ORDER.compare(first.username(), second.username());
        if (order != 0) return order;
        order = first.username().compareTo(second.username());
        return order != 0 ? order : Long.compare(first.userId(), second.userId());
    }

    public static List<LeaderboardEntry> sort(List<LeaderboardEntry> entries) {
        return mergeSort(new ArrayList<>(entries));
    }

    private static List<LeaderboardEntry> mergeSort(List<LeaderboardEntry> entries) {
        if (entries.size() < 2) return entries;
        int middle = entries.size() / 2;
        List<LeaderboardEntry> left = mergeSort(new ArrayList<>(entries.subList(0, middle)));
        List<LeaderboardEntry> right = mergeSort(new ArrayList<>(entries.subList(middle, entries.size())));
        List<LeaderboardEntry> merged = new ArrayList<>(entries.size());
        int i = 0, j = 0;
        while (i < left.size() && j < right.size()) {
            if (compare(left.get(i), right.get(j)) <= 0) merged.add(left.get(i++));
            else merged.add(right.get(j++));
        }
        while (i < left.size()) merged.add(left.get(i++));
        while (j < right.size()) merged.add(right.get(j++));
        return merged;
    }
}
