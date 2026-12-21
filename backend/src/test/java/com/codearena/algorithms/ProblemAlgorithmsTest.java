package com.codearena.algorithms;

import com.codearena.dto.ProblemResponse;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProblemAlgorithmsTest {
    private final ProblemResponse hard = problem(3L, "Zebra Search", "HARD", Set.of("graphs"));
    private final ProblemResponse easy = problem(1L, "Array Pair", "EASY", Set.of("arrays"));
    private final ProblemResponse medium = problem(2L, "Binary Search", "MEDIUM", Set.of("search"));

    @Test
    void searchSorterLookupAndUniqueTagsWork() {
        List<ProblemResponse> input = List.of(hard, easy, medium);
        assertEquals(List.of(medium, hard), ProblemSearch.byTitle(input, "search").stream()
                .sorted((a, b) -> a.id().compareTo(b.id())).toList());
        assertEquals(List.of(easy, medium, hard), ProblemSorter.byTitle(input));
        assertEquals(List.of(easy, medium, hard), ProblemSorter.byDifficulty(input));
        ProblemLookup lookup = new ProblemLookup(input);
        assertEquals(easy, lookup.find(1L).orElseThrow());
        assertTrue(lookup.find(99L).isEmpty());
        assertEquals(Set.of("arrays", "search"), UniqueTagManager.normalize(List.of("Arrays", " arrays ", "Search")));
    }

    private ProblemResponse problem(Long id, String title, String difficulty, Set<String> tags) {
        Instant now = Instant.now();
        return new ProblemResponse(id, title.toLowerCase().replace(' ', '-'), title, "Description", difficulty,
                "Category", "Constraints", "Input", "Output", "Explanation", tags, now, now);
    }
}
