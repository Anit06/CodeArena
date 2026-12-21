package com.codearena.algorithms;

import com.codearena.entity.Contest;
import org.springframework.stereotype.Component;
import java.util.Collection;
import java.util.Comparator;
import java.util.PriorityQueue;
import java.util.ArrayList;
import java.util.List;

/** Start-time priority queue. Bulk construction/add is O(n log n); peek O(1), poll O(log n), space O(n). */
@Component
public class ContestScheduler {
    private final PriorityQueue<Contest> scheduled = new PriorityQueue<>(
            Comparator.comparing(Contest::getStartTime).thenComparing(Contest::getId));

    public synchronized void scheduleAll(Collection<Contest> contests) { scheduled.addAll(contests); }
    public synchronized Contest nextContest() { return scheduled.poll(); }
    public synchronized Contest peekNext() { return scheduled.peek(); }
    public synchronized int size() { return scheduled.size(); }
    public synchronized void clear() { scheduled.clear(); }

    /** One-shot schedule built from current database records; no permanent state is retained. */
    public List<Contest> orderByStartTime(Collection<Contest> contests) {
        PriorityQueue<Contest> current = new PriorityQueue<>(
                Comparator.comparing(Contest::getStartTime).thenComparing(Contest::getId));
        current.addAll(contests);
        List<Contest> ordered = new ArrayList<>(current.size());
        while (!current.isEmpty()) ordered.add(current.poll());
        return ordered;
    }
}
