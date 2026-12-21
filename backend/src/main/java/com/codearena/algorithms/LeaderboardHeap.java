package com.codearena.algorithms;

import com.codearena.dto.LeaderboardEntry;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

/** Retains only K best entries: O(n log k) time and O(k) heap space, then sorts those K entries. */
public final class LeaderboardHeap {
    private LeaderboardHeap() { }
    public static List<LeaderboardEntry> topK(List<LeaderboardEntry> entries, int limit) {
        if (limit <= 0) return List.of();
        Comparator<LeaderboardEntry> worstFirst = LeaderboardSorter::compare;
        PriorityQueue<LeaderboardEntry> heap = new PriorityQueue<>(worstFirst.reversed());
        for (LeaderboardEntry entry : entries) {
            if (heap.size() < limit) heap.offer(entry);
            else if (LeaderboardSorter.compare(entry, heap.peek()) < 0) {
                heap.poll();
                heap.offer(entry);
            }
        }
        return LeaderboardSorter.sort(new ArrayList<>(heap));
    }
}
