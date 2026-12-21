package com.codearena.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SubmissionRequest(
        @NotNull @Positive Long problemId,
        @NotBlank @Size(max = 50_000) String sourceCode,
        @NotBlank @Pattern(regexp = "JAVA", flags = Pattern.Flag.CASE_INSENSITIVE) String language,
        @Positive Long contestId
) {
    public SubmissionRequest(Long problemId, String sourceCode, String language) {
        this(problemId, sourceCode, language, null);
    }
}
