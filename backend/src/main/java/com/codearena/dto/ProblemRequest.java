package com.codearena.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record ProblemRequest(
        @NotBlank @Size(max = 160) String title,
        @NotBlank @Size(max = 20_000) String description,
        @NotBlank @Pattern(regexp = "EASY|MEDIUM|HARD", flags = Pattern.Flag.CASE_INSENSITIVE) String difficulty,
        @NotBlank @Size(max = 100) String category,
        @NotBlank @Size(max = 10_000) String constraints,
        @NotBlank @Size(max = 10_000) String sampleInput,
        @NotBlank @Size(max = 10_000) String sampleOutput,
        @NotBlank @Size(max = 10_000) String expectedExplanation,
        @NotEmpty @Size(max = 20) Set<@NotBlank @Size(max = 40) String> tags
) { }
