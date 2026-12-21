package com.codearena.algorithms;

import com.codearena.entity.Contest;
import java.util.ArrayList;
import java.util.List;

/** Manual case-insensitive substring search: O(c * t * q) time, O(m) output space. */
public final class ContestSearch {
    private ContestSearch() { }

    public static List<Contest> byTitle(List<Contest> contests, String query) {
        List<Contest> matches = new ArrayList<>();
        if (query == null || query.isBlank()) return matches;
        String target = query.trim();
        for (Contest contest : contests) if (containsIgnoreCase(contest.getTitle(), target)) matches.add(contest);
        return matches;
    }

    private static boolean containsIgnoreCase(String title, String query) {
        if (query.length() > title.length()) return false;
        for (int start = 0; start <= title.length() - query.length(); start++) {
            int offset = 0;
            while (offset < query.length()
                    && Character.toLowerCase(title.charAt(start + offset)) == Character.toLowerCase(query.charAt(offset))) offset++;
            if (offset == query.length()) return true;
        }
        return false;
    }
}
