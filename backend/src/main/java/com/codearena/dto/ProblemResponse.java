package com.codearena.dto;

import com.codearena.entity.Problem;
import java.time.Instant;
import java.util.Set;

public record ProblemResponse(Long id, String slug, String title, String description, String difficulty,
                              String category, String constraints, String sampleInput, String sampleOutput,
                              String expectedExplanation, Set<String> tags, Instant createdAt, Instant updatedAt) {
    public static ProblemResponse from(Problem problem) {
        return new ProblemResponse(problem.getId(), problem.getSlug(), problem.getTitle(), problem.getDescription(),
                problem.getDifficulty(), problem.getCategory(), problem.getConstraints(), problem.getSampleInput(),
                problem.getSampleOutput(), problem.getExpectedExplanation(), Set.copyOf(problem.getTags()),
                problem.getCreatedAt(), problem.getUpdatedAt());
    }
}
