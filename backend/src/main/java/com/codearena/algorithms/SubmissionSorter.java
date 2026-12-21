package com.codearena.algorithms;

import com.codearena.dto.SubmissionResponse;
import com.codearena.dto.SubmissionSummaryResponse;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Custom stable merge sort. Each ordering is O(n log n) time and O(n) auxiliary space. */
public final class SubmissionSorter {
    private SubmissionSorter() { }

    public static List<SubmissionResponse> bySubmissionDate(List<SubmissionResponse> values) {
        return sort(values, Comparator.comparing(SubmissionResponse::submittedAt).reversed());
    }

    public static List<SubmissionResponse> byExecutionTime(List<SubmissionResponse> values) {
        return sort(values, Comparator.comparing(SubmissionResponse::executionTimeMs,
                Comparator.nullsLast(Long::compareTo)));
    }

    public static List<SubmissionResponse> byScore(List<SubmissionResponse> values) {
        return sort(values, Comparator.comparing(SubmissionResponse::score,
                Comparator.nullsLast(java.util.Comparator.reverseOrder())));
    }

    public static List<SubmissionSummaryResponse> bySummaryDate(List<SubmissionSummaryResponse> values) {
        return mergeSort(values, Comparator.comparing(SubmissionSummaryResponse::submittedAt).reversed());
    }

    private static <T> List<T> mergeSort(List<T> values, Comparator<T> comparator) {
        if (values.size() < 2) return new ArrayList<>(values);
        int middle = values.size() / 2;
        List<T> left = mergeSort(values.subList(0, middle), comparator);
        List<T> right = mergeSort(values.subList(middle, values.size()), comparator);
        List<T> result = new ArrayList<>(values.size());
        int first = 0, second = 0;
        while (first < left.size() && second < right.size()) {
            if (comparator.compare(left.get(first), right.get(second)) <= 0) result.add(left.get(first++));
            else result.add(right.get(second++));
        }
        while (first < left.size()) result.add(left.get(first++));
        while (second < right.size()) result.add(right.get(second++));
        return result;
    }

    private static List<SubmissionResponse> sort(List<SubmissionResponse> values,
                                                  Comparator<SubmissionResponse> comparator) {
        if (values.size() < 2) return new ArrayList<>(values);
        int middle = values.size() / 2;
        List<SubmissionResponse> left = sort(values.subList(0, middle), comparator);
        List<SubmissionResponse> right = sort(values.subList(middle, values.size()), comparator);
        List<SubmissionResponse> result = new ArrayList<>(values.size());
        int first = 0, second = 0;
        while (first < left.size() && second < right.size()) {
            if (comparator.compare(left.get(first), right.get(second)) <= 0) result.add(left.get(first++));
            else result.add(right.get(second++));
        }
        while (first < left.size()) result.add(left.get(first++));
        while (second < right.size()) result.add(right.get(second++));
        return result;
    }
}
