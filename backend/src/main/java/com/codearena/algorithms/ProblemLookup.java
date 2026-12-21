package com.codearena.algorithms;

import com.codearena.dto.ProblemResponse;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Builds an ID index in O(n) time/space; each following lookup is O(1) average time. */
public final class ProblemLookup {
    private final Map<Long, ProblemResponse> byId;

    public ProblemLookup(List<ProblemResponse> problems) {
        byId = new HashMap<>(Math.max(16, problems.size() * 2));
        for (ProblemResponse problem : problems) byId.put(problem.id(), problem);
    }

    public Optional<ProblemResponse> find(long id) { return Optional.ofNullable(byId.get(id)); }
    public int size() { return byId.size(); }
}
