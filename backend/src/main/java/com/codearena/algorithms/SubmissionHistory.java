package com.codearena.algorithms;

import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Stack;
import java.util.HashMap;

/** Per-user Stack of recent submission IDs. Push/peek are O(1); copying k recent IDs is O(k). */
@Component
public class SubmissionHistory {
    private static final int MAX_HISTORY = 100;
    private final Map<Long, Stack<Long>> historyByUser = new HashMap<>();

    public synchronized void record(long userId, long submissionId) {
        Stack<Long> history = historyByUser.computeIfAbsent(userId, ignored -> new Stack<>());
        history.push(submissionId);
        if (history.size() > MAX_HISTORY) history.remove(0);
    }

    public synchronized Optional<Long> mostRecent(long userId) {
        Stack<Long> history = historyByUser.get(userId);
        return history == null || history.empty() ? Optional.empty() : Optional.of(history.peek());
    }

    public synchronized List<Long> recent(long userId, int limit) {
        Stack<Long> history = historyByUser.get(userId);
        if (history == null || limit <= 0) return List.of();
        List<Long> result = new ArrayList<>(Math.min(limit, history.size()));
        for (int index = history.size() - 1; index >= 0 && result.size() < limit; index--) result.add(history.get(index));
        return List.copyOf(result);
    }
}
