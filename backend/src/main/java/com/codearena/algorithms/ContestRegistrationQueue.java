package com.codearena.algorithms;

import org.springframework.stereotype.Component;
import java.util.ArrayDeque;
import java.util.Optional;
import java.util.Queue;

/** FIFO queue of persisted participant IDs. Enqueue/dequeue O(1) average; space O(n). */
@Component
public class ContestRegistrationQueue {
    private final Queue<Long> pendingParticipantIds = new ArrayDeque<>();

    public synchronized void enqueue(long participantId) { pendingParticipantIds.offer(participantId); }
    public synchronized Optional<Long> dequeue() { return Optional.ofNullable(pendingParticipantIds.poll()); }
    public synchronized Optional<Long> enqueueAndDequeue(long participantId) {
        pendingParticipantIds.offer(participantId);
        return Optional.ofNullable(pendingParticipantIds.poll());
    }
    public synchronized int size() { return pendingParticipantIds.size(); }
}
