package com.codearena.algorithms;

import com.codearena.entity.Contest;
import java.util.ArrayList;
import java.util.List;

/** Stable merge sort by start time or title: O(n log n) time and O(n) auxiliary space. */
public final class ContestSorter {
    private ContestSorter() { }

    public static List<Contest> byStartTime(List<Contest> contests) {
        return mergeSort(new ArrayList<>(contests), true);
    }

    public static List<Contest> byTitle(List<Contest> contests) {
        return mergeSort(new ArrayList<>(contests), false);
    }

    private static List<Contest> mergeSort(List<Contest> values, boolean byTime) {
        if (values.size() < 2) return values;
        int middle = values.size() / 2;
        List<Contest> left = mergeSort(new ArrayList<>(values.subList(0, middle)), byTime);
        List<Contest> right = mergeSort(new ArrayList<>(values.subList(middle, values.size())), byTime);
        List<Contest> result = new ArrayList<>(values.size());
        int first = 0, second = 0;
        while (first < left.size() && second < right.size()) {
            if (compare(left.get(first), right.get(second), byTime) <= 0) result.add(left.get(first++));
            else result.add(right.get(second++));
        }
        while (first < left.size()) result.add(left.get(first++));
        while (second < right.size()) result.add(right.get(second++));
        return result;
    }

    private static int compare(Contest first, Contest second, boolean byTime) {
        if (!byTime) return first.getTitle().compareToIgnoreCase(second.getTitle());
        int order = first.getStartTime().compareTo(second.getStartTime());
        return order != 0 ? order : first.getTitle().compareToIgnoreCase(second.getTitle());
    }
}
