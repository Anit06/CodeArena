package com.codearena.service;

import com.codearena.dto.EvaluationResult;
import com.codearena.dto.TestCaseResult;
import com.codearena.entity.Problem;
import com.codearena.entity.SubmissionStatus;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Evaluates only an exact preconfigured Two Sum implementation; submitted source is never compiled or run. */
@Component
public class JavaSubmissionEvaluator implements SubmissionEvaluator {
    private static final String TWO_SUM_SLUG = "two-sum";
    private static final String TWO_SUM_REFERENCE = """
            class Solution {
                public int[] twoSum(int[] nums, int target) {
                    java.util.Map<Integer, Integer> indices = new java.util.HashMap<>();
                    for (int i = 0; i < nums.length; i++) {
                        int complement = target - nums[i];
                        if (indices.containsKey(complement)) {
                            return new int[] { indices.get(complement), i };
                        }
                        indices.put(nums[i], i);
                    }
                    return new int[] {};
                }
            }
            """;

    @Override
    public EvaluationResult evaluate(Problem problem, String sourceCode) {
        if (!TWO_SUM_SLUG.equals(problem.getSlug()) || !sameCode(sourceCode, TWO_SUM_REFERENCE)) {
            return new EvaluationResult(SubmissionStatus.WRONG_ANSWER, 0, 0,
                    "PREDEFINED_REFERENCE_ONLY",
                    "This MVP does not execute submitted Java. The source did not match a configured reference solution.",
                    List.of());
        }

        long started = System.nanoTime();
        List<TwoSumCase> testCases = List.of(
                new TwoSumCase("example-1", new int[]{2, 7, 11, 15}, 9, new int[]{0, 1}),
                new TwoSumCase("example-2", new int[]{3, 2, 4}, 6, new int[]{1, 2}),
                new TwoSumCase("duplicate-values", new int[]{3, 3}, 6, new int[]{0, 1})
        );
        List<TestCaseResult> results = new ArrayList<>(testCases.size());
        boolean allPassed = true;
        for (TwoSumCase testCase : testCases) {
            int[] actual = trustedTwoSum(testCase.numbers(), testCase.target());
            boolean passed = Arrays.equals(testCase.expected(), actual);
            allPassed &= passed;
            results.add(new TestCaseResult(testCase.name(), Arrays.toString(testCase.expected()),
                    Arrays.toString(actual), passed));
        }
        long elapsedMs = Math.max(1, (System.nanoTime() - started) / 1_000_000);
        return new EvaluationResult(allPassed ? SubmissionStatus.ACCEPTED : SubmissionStatus.WRONG_ANSWER,
                allPassed ? 100 : 0, elapsedMs, "PREDEFINED_REFERENCE_ONLY",
                "Only the trusted built-in reference implementation ran against fixed test cases; submitted source was not run.",
                List.copyOf(results));
    }

    public static String twoSumReferenceSource() { return TWO_SUM_REFERENCE; }

    private boolean sameCode(String submitted, String reference) {
        return submitted != null && submitted.replaceAll("\\s+", "").equals(reference.replaceAll("\\s+", ""));
    }

    private int[] trustedTwoSum(int[] numbers, int target) {
        for (int first = 0; first < numbers.length; first++) {
            for (int second = first + 1; second < numbers.length; second++) {
                if (numbers[first] + numbers[second] == target) return new int[]{first, second};
            }
        }
        return new int[0];
    }

    private record TwoSumCase(String name, int[] numbers, int target, int[] expected) { }
}
