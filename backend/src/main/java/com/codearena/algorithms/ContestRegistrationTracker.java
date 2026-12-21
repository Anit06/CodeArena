package com.codearena.algorithms;

import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Runtime duplicate guard backed by sets. Average add/contains O(1); space O(r) unique pairs. */
@Component
public class ContestRegistrationTracker {
    private final Map<Long, Set<Long>> contestsByUser = new HashMap<>();

    public synchronized boolean markRegistered(long userId, long contestId) {
        return contestsByUser.computeIfAbsent(userId, ignored -> new HashSet<>()).add(contestId);
    }

    public synchronized boolean isRegistered(long userId, long contestId) {
        return contestsByUser.getOrDefault(userId, Set.of()).contains(contestId);
    }
}
