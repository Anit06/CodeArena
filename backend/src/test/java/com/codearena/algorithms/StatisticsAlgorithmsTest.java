package com.codearena.algorithms;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class StatisticsAlgorithmsTest {
    @Test
    void statusAggregationAndAcceptanceRateHandleEmptyAndMixedData() {
        StatisticsAggregator aggregator = new StatisticsAggregator();
        var emptyStatuses = aggregator.submissionStatuses(List.of());
        assertEquals(6, emptyStatuses.size());
        assertTrue(emptyStatuses.stream().allMatch(row -> row.count() == 0));
        assertEquals(0, aggregator.acceptanceRate(0, 0));
        assertEquals(33.33, aggregator.acceptanceRate(1, 3));
        assertEquals(2, aggregator.submissionStatuses(List.of(
                new StatisticsAggregator.StatusFact("ACCEPTED", 2))).stream()
                .filter(row -> row.status().equals("ACCEPTED")).findFirst().orElseThrow().count());
    }

    @Test
    void frequencyCounterMergesGroupedCounts() {
        FrequencyCounter<String> counter = new FrequencyCounter<>();
        counter.add("ACCEPTED", 2);
        counter.add("ACCEPTED");
        counter.add("WRONG_ANSWER", 4);
        assertEquals(3, counter.count("ACCEPTED"));
        assertEquals(4, counter.snapshot().get("WRONG_ANSWER"));
    }

    @Test
    void activityWindowFillsMissingDaysAndSlidesSevenDayTotal() {
        LocalDate start = LocalDate.of(2026, 1, 1);
        var days = new ActivityWindowCalculator().calculate(start, 9,
                Map.of(start, 1L, start.plusDays(1), 2L, start.plusDays(8), 4L));
        assertEquals(9, days.size());
        assertEquals(3, days.get(1).rollingSevenDayCount());
        assertEquals(0, days.get(7).submissionCount());
        assertEquals(4, days.get(8).rollingSevenDayCount());
    }

    @Test
    void statisticsMergeSortIsStable() {
        record Item(String name, int count, int insertion) { }
        Item first = new Item("first", 2, 1);
        Item second = new Item("second", 2, 2);
        var sorted = StatisticsSorter.sort(List.of(first, second), (a, b) -> Integer.compare(a.count(), b.count()));
        assertSame(first, sorted.get(0));
        assertSame(second, sorted.get(1));
    }
}
