package com.codearena.service;

import com.codearena.dto.EvaluationResult;
import com.codearena.entity.Problem;

/** Defines a replaceable evaluation strategy. Implementations must never execute untrusted code in-process. */
public interface SubmissionEvaluator {
    EvaluationResult evaluate(Problem problem, String sourceCode);
}
