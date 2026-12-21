package com.codearena.dto;

import com.codearena.entity.Problem;

public record ContestProblemResponse(Long id, String slug, String title, String difficulty, String category) {
    public static ContestProblemResponse from(Problem problem) {
        return new ContestProblemResponse(problem.getId(), problem.getSlug(), problem.getTitle(),
                problem.getDifficulty(), problem.getCategory());
    }
}
