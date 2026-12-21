package com.codearena.algorithms;

import java.util.HashMap;
import java.util.Map;

/** Expected O(1) frequency update/lookup; O(k) space for k distinct keys. */
public final class FrequencyCounter<K> {
    private final Map<K, Long> frequencies = new HashMap<>();

    public void add(K key) { add(key, 1); }
    public void add(K key, long amount) {
        if (amount < 0) throw new IllegalArgumentException("Frequency increments cannot be negative");
        frequencies.merge(key, amount, Long::sum);
    }
    public long count(K key) { return frequencies.getOrDefault(key, 0L); }
    public Map<K, Long> snapshot() { return Map.copyOf(frequencies); }
}
