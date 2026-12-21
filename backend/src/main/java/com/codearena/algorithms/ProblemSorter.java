package com.codearena.algorithms;

import com.codearena.dto.ProblemResponse;
import java.util.ArrayList;
import java.util.List;

/** Stable merge sort: O(n log n) time and O(n) auxiliary space. */
public final class ProblemSorter {
    private ProblemSorter() { }

    public static List<ProblemResponse> byTitle(List<ProblemResponse> problems) {
        return mergeSort(new ArrayList<>(problems), true);
    }

    public static List<ProblemResponse> byDifficulty(List<ProblemResponse> problems) {
        return mergeSort(new ArrayList<>(problems), false);
    }

    private static List<ProblemResponse> mergeSort(List<ProblemResponse> values, boolean titleOnly) {
        if (values.size() < 2) return values;
        int middle = values.size() / 2;
        List<ProblemResponse> left = mergeSort(new ArrayList<>(values.subList(0, middle)), titleOnly);
        List<ProblemResponse> right = mergeSort(new ArrayList<>(values.subList(middle, values.size())), titleOnly);
        List<ProblemResponse> merged = new ArrayList<>(values.size());
        int i = 0, j = 0;
        while (i < left.size() && j < right.size()) {
            if (compare(left.get(i), right.get(j), titleOnly) <= 0) merged.add(left.get(i++));
            else merged.add(right.get(j++));
        }
        while (i < left.size()) merged.add(left.get(i++));
        while (j < right.size()) merged.add(right.get(j++));
        return merged;
    }

    private static int compare(ProblemResponse first, ProblemResponse second, boolean titleOnly) {
        if (titleOnly) return first.title().compareToIgnoreCase(second.title());
        int difficultyOrder = Integer.compare(rank(first.difficulty()), rank(second.difficulty()));
        return difficultyOrder != 0 ? difficultyOrder : first.title().compareToIgnoreCase(second.title());
    }

    private static int rank(String difficulty) {
        return switch (difficulty.toUpperCase(java.util.Locale.ROOT)) {
            case "EASY" -> 0;
            case "MEDIUM" -> 1;
            case "HARD" -> 2;
            default -> 3;
        };
    }
}
