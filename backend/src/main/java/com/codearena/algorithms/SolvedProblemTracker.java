package com.codearena.algorithms;

import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** HashSet-backed per-user solved IDs. Add/contains are O(1) average; space is O(u) solved pairs. */
@Component
public class SolvedProblemTracker {
    private final Map<Long, Set<Long>> solvedByUser = new HashMap<>();

    public synchronized boolean markSolved(long userId, long problemId) {
        return solvedByUser.computeIfAbsent(userId, ignored -> new HashSet<>()).add(problemId);
    }

    public synchronized boolean hasSolved(long userId, long problemId) {
        return solvedByUser.getOrDefault(userId, Set.of()).contains(problemId);
    }

    public synchronized int solvedCount(long userId) {
        return solvedByUser.getOrDefault(userId, Set.of()).size();
    }
}
