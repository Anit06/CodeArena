package com.codearena.algorithms;

import com.codearena.dto.SubmissionResponse;
import com.codearena.entity.SubmissionStatus;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SubmissionAlgorithmsTest {
    @Test
    void queuePreservesFifoOrder() {
        SubmissionQueue queue = new SubmissionQueue();
        assertTrue(queue.dequeue().isEmpty());
        queue.enqueue(4);
        queue.enqueue(8);
        assertEquals(Optional.of(4L), queue.dequeue());
        assertEquals(Optional.of(8L), queue.dequeue());
        assertEquals(0, queue.size());
    }

    @Test
    void statusTrackerAndSolvedSetIndexByIds() {
        SubmissionTracker tracker = new SubmissionTracker();
        tracker.update(9, SubmissionStatus.PENDING);
        tracker.update(9, SubmissionStatus.ACCEPTED);
        assertEquals(Optional.of(SubmissionStatus.ACCEPTED), tracker.statusOf(9));
        assertTrue(tracker.statusOf(100).isEmpty());

        SolvedProblemTracker solved = new SolvedProblemTracker();
        assertTrue(solved.markSolved(2, 44));
        assertFalse(solved.markSolved(2, 44));
        assertTrue(solved.hasSolved(2, 44));
        assertEquals(1, solved.solvedCount(2));
        assertFalse(solved.hasSolved(3, 44));
    }

    @Test
    void stackHistoryReturnsNewestFirst() {
        SubmissionHistory history = new SubmissionHistory();
        history.record(3, 10);
        history.record(3, 11);
        history.record(3, 12);
        assertEquals(Optional.of(12L), history.mostRecent(3));
        assertEquals(List.of(12L, 11L), history.recent(3, 2));
    }

    @Test
    void customSortOrdersByDateTimeAndScore() {
        Instant firstDate = Instant.parse("2026-01-01T00:00:00Z");
        SubmissionResponse first = response(1, firstDate, 15L, 60);
        SubmissionResponse second = response(2, firstDate.plusSeconds(1), 5L, 100);
        SubmissionResponse third = response(3, firstDate.plusSeconds(2), 10L, 20);
        List<SubmissionResponse> input = List.of(first, second, third);

        assertEquals(List.of(third, second, first), SubmissionSorter.bySubmissionDate(input));
        assertEquals(List.of(second, third, first), SubmissionSorter.byExecutionTime(input));
        assertEquals(List.of(second, first, third), SubmissionSorter.byScore(input));
    }

    private SubmissionResponse response(long id, Instant date, long executionTime, int score) {
        return new SubmissionResponse(id, 1L, "Two Sum", "source", "JAVA", SubmissionStatus.ACCEPTED.name(),
                executionTime, score, date, null);
    }
}
