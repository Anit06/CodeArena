package com.codearena.algorithms;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

/** HashSet-backed tag normalization. Average O(t) time and O(u) space for t inputs and u unique tags. */
public final class UniqueTagManager {
    private UniqueTagManager() { }

    public static Set<String> normalize(Collection<String> tags) {
        Set<String> unique = new HashSet<>();
        for (String tag : tags) {
            if (tag != null && !tag.isBlank()) unique.add(tag.trim().toLowerCase(java.util.Locale.ROOT));
        }
        return unique;
    }
}
