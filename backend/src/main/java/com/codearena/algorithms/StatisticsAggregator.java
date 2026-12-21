package com.codearena.algorithms;

import com.codearena.entity.SubmissionStatus;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Combines grouped status totals with a HashMap-backed counter in expected O(g) time/O(s) space. */
public final class StatisticsAggregator {
    public record StatusFact(String status, long count) { }
    public record StatusTotal(String status, long count) { }

    public List<StatusTotal> submissionStatuses(List<StatusFact> facts) {
        FrequencyCounter<String> frequencies = new FrequencyCounter<>();
        facts.forEach(fact -> frequencies.add(fact.status(), fact.count()));
        Map<String, Long> grouped = frequencies.snapshot();
        Map<String, Long> complete = new LinkedHashMap<>();
        for (SubmissionStatus status : SubmissionStatus.values()) {
            complete.put(status.name(), grouped.getOrDefault(status.name(), 0L));
        }
        return complete.entrySet().stream().map(entry -> new StatusTotal(entry.getKey(), entry.getValue())).toList();
    }

    public double acceptanceRate(long accepted, long total) {
        if (total <= 0) return 0;
        return Math.round(accepted * 10_000.0 / total) / 100.0;
    }
}
