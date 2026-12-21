package com.codearena.algorithms;

import com.codearena.entity.Contest;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ContestAlgorithmsTest {
    @Test
    void lookupIndexesContestsById() {
        Contest first = mock(Contest.class);
        Contest second = mock(Contest.class);
        when(first.getId()).thenReturn(10L);
        when(second.getId()).thenReturn(20L);
        ContestLookup lookup = new ContestLookup(List.of(first, second));
        assertEquals(Optional.of(second), lookup.find(20));
        assertTrue(lookup.find(99).isEmpty());
        assertEquals(2, lookup.size());
    }

    @Test
    void registrationTrackerRejectsDuplicateUserContestPair() {
        ContestRegistrationTracker tracker = new ContestRegistrationTracker();
        assertTrue(tracker.markRegistered(3, 8));
        assertFalse(tracker.markRegistered(3, 8));
        assertFalse(tracker.isRegistered(4, 8));
    }

    @Test
    void priorityQueueSchedulesByStartTimeAndRegistrationQueueIsFifo() {
        Contest later = contest("Later", 20);
        Contest earlier = contest("Earlier", 10);
        ContestScheduler scheduler = new ContestScheduler();
        scheduler.scheduleAll(List.of(later, earlier));
        assertEquals("Earlier", scheduler.peekNext().getTitle());
        assertEquals("Earlier", scheduler.nextContest().getTitle());
        assertEquals("Later", scheduler.nextContest().getTitle());

        ContestRegistrationQueue queue = new ContestRegistrationQueue();
        assertTrue(queue.dequeue().isEmpty());
        queue.enqueue(55);
        queue.enqueue(56);
        assertEquals(Optional.of(55L), queue.dequeue());
        assertEquals(Optional.of(56L), queue.dequeue());
    }

    @Test
    void contestSearchAndMergeSortProduceExpectedOrder() {
        Contest alphaLater = contest("Alpha", 30);
        Contest betaSoon = contest("Beta", 10);
        Contest alphaSoon = contest("Alpha Early", 20);
        List<Contest> input = List.of(alphaLater, betaSoon, alphaSoon);
        assertEquals(List.of(alphaLater, alphaSoon), ContestSearch.byTitle(input, "alpha"));
        assertEquals(List.of(betaSoon, alphaSoon, alphaLater), ContestSorter.byStartTime(input));
        assertEquals(List.of(alphaLater, alphaSoon, betaSoon), ContestSorter.byTitle(input));
    }

    private Contest contest(String title, long secondsAfterEpoch) {
        Contest contest = new Contest();
        contest.setTitle(title);
        contest.setStartTime(Instant.EPOCH.plusSeconds(secondsAfterEpoch));
        contest.setEndTime(Instant.EPOCH.plusSeconds(secondsAfterEpoch + 60));
        return contest;
    }
}
