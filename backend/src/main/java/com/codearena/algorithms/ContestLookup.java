package com.codearena.algorithms;

import com.codearena.entity.Contest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Batch ID index: O(n) build time/space; O(1) average lookup. The database remains authoritative. */
public final class ContestLookup {
    private final Map<Long, Contest> contestsById = new HashMap<>();

    public ContestLookup(List<Contest> contests) {
        for (Contest contest : contests) contestsById.put(contest.getId(), contest);
    }

    public Optional<Contest> find(long id) { return Optional.ofNullable(contestsById.get(id)); }
    public int size() { return contestsById.size(); }
}
