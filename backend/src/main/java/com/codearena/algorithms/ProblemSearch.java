package com.codearena.algorithms;

import com.codearena.dto.ProblemResponse;
import java.util.ArrayList;
import java.util.List;

/** Naive case-insensitive substring search: O(p * l * q) time and O(r) output space. */
public final class ProblemSearch {
    private ProblemSearch() { }

    public static List<ProblemResponse> byTitle(List<ProblemResponse> problems, String query) {
        List<ProblemResponse> matches = new ArrayList<>();
        if (query == null || query.isBlank()) return matches;
        for (ProblemResponse problem : problems) {
            if (containsIgnoreCase(problem.title(), query.trim())) matches.add(problem);
        }
        return matches;
    }

    private static boolean containsIgnoreCase(String value, String query) {
        if (query.length() > value.length()) return false;
        for (int start = 0; start <= value.length() - query.length(); start++) {
            int offset = 0;
            while (offset < query.length()
                    && Character.toLowerCase(value.charAt(start + offset)) == Character.toLowerCase(query.charAt(offset))) offset++;
            if (offset == query.length()) return true;
        }
        return false;
    }
}
