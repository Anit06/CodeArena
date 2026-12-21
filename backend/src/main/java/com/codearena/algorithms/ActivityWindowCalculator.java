package com.codearena.algorithms;

import java.time.LocalDate;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Map;

/** Fills a date range and computes trailing seven-day totals with a sliding window: O(d) time, O(7 + d) output space. */
public final class ActivityWindowCalculator {
    public record ActivityDay(LocalDate date, long submissionCount, long rollingSevenDayCount) { }

    public List<ActivityDay> calculate(LocalDate startDate, int days, Map<LocalDate, Long> counts) {
        if (days < 1) throw new IllegalArgumentException("Window must contain at least one day");
        List<ActivityDay> result = new ArrayList<>(days);
        Deque<Long> window = new ArrayDeque<>(7);
        long rollingTotal = 0;
        for (int offset = 0; offset < days; offset++) {
            LocalDate date = startDate.plusDays(offset);
            long count = counts.getOrDefault(date, 0L);
            window.addLast(count);
            rollingTotal += count;
            if (window.size() > 7) rollingTotal -= window.removeFirst();
            result.add(new ActivityDay(date, count, rollingTotal));
        }
        return result;
    }
}
