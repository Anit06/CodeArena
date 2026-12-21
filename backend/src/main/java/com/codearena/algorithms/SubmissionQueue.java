package com.codearena.algorithms;

import org.springframework.stereotype.Component;
import java.util.ArrayDeque;
import java.util.Optional;
import java.util.Queue;

/** FIFO pending-ID queue. Enqueue and dequeue are O(1) average time; space is O(n). */
@Component
public class SubmissionQueue {
    private final Queue<Long> pending = new ArrayDeque<>();

    public synchronized void enqueue(long submissionId) { pending.offer(submissionId); }
    public synchronized Optional<Long> dequeue() { return Optional.ofNullable(pending.poll()); }
    public synchronized Optional<Long> enqueueAndDequeue(long submissionId) {
        pending.offer(submissionId);
        return Optional.ofNullable(pending.poll());
    }
    public synchronized int size() { return pending.size(); }
}
