package com.codearena.algorithms;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Stable generic merge sort: O(n log n) time and O(n) auxiliary space. */
public final class StatisticsSorter {
    private StatisticsSorter() { }

    public static <T> List<T> sort(List<T> values, Comparator<? super T> comparator) {
        return mergeSort(new ArrayList<>(values), comparator);
    }

    private static <T> List<T> mergeSort(List<T> values, Comparator<? super T> comparator) {
        if (values.size() < 2) return values;
        int middle = values.size() / 2;
        List<T> left = mergeSort(new ArrayList<>(values.subList(0, middle)), comparator);
        List<T> right = mergeSort(new ArrayList<>(values.subList(middle, values.size())), comparator);
        List<T> result = new ArrayList<>(values.size());
        int i = 0, j = 0;
        while (i < left.size() && j < right.size()) {
            if (comparator.compare(left.get(i), right.get(j)) <= 0) result.add(left.get(i++));
            else result.add(right.get(j++));
        }
        while (i < left.size()) result.add(left.get(i++));
        while (j < right.size()) result.add(right.get(j++));
        return result;
    }
}
