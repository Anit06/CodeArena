package com.codearena.algorithms;

import com.codearena.entity.SubmissionStatus;
import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** In-memory status index. Average update and lookup are O(1); space is O(n) tracked submissions. */
@Component
public class SubmissionTracker {
    private final Map<Long, SubmissionStatus> statuses = new HashMap<>();

    public synchronized void update(long submissionId, SubmissionStatus status) { statuses.put(submissionId, status); }
    public synchronized Optional<SubmissionStatus> statusOf(long submissionId) { return Optional.ofNullable(statuses.get(submissionId)); }
    public synchronized int size() { return statuses.size(); }
}
