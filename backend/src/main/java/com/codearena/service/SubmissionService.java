package com.codearena.service;

import com.codearena.algorithms.SolvedProblemTracker;
import com.codearena.algorithms.SubmissionHistory;
import com.codearena.algorithms.SubmissionQueue;
import com.codearena.algorithms.SubmissionSorter;
import com.codearena.algorithms.SubmissionTracker;
import com.codearena.dto.EvaluationResult;
import com.codearena.dto.SubmissionRequest;
import com.codearena.dto.SubmissionResponse;
import com.codearena.dto.SubmissionResultResponse;
import com.codearena.dto.SubmissionSummaryResponse;
import com.codearena.entity.Problem;
import com.codearena.entity.Contest;
import com.codearena.entity.Submission;
import com.codearena.entity.SubmissionStatus;
import com.codearena.entity.User;
import com.codearena.exception.ResourceNotFoundException;
import com.codearena.exception.ContestRuleViolationException;
import com.codearena.repository.ContestParticipantRepository;
import com.codearena.repository.ContestRepository;
import com.codearena.repository.ProblemRepository;
import com.codearena.repository.SubmissionRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SubmissionService {
    private final SubmissionRepository submissionRepository;
    private final ProblemRepository problemRepository;
    private final ContestRepository contestRepository;
    private final ContestParticipantRepository participantRepository;
    private final SubmissionEvaluator evaluator;
    private final SubmissionQueue submissionQueue;
    private final SubmissionTracker submissionTracker;
    private final SolvedProblemTracker solvedProblemTracker;
    private final SubmissionHistory submissionHistory;
    private final ObjectMapper objectMapper;

    public SubmissionService(SubmissionRepository submissionRepository, ProblemRepository problemRepository,
                             ContestRepository contestRepository, ContestParticipantRepository participantRepository,
                             SubmissionEvaluator evaluator, SubmissionQueue submissionQueue,
                             SubmissionTracker submissionTracker, SolvedProblemTracker solvedProblemTracker,
                             SubmissionHistory submissionHistory, ObjectMapper objectMapper) {
        this.submissionRepository = submissionRepository;
        this.problemRepository = problemRepository;
        this.contestRepository = contestRepository;
        this.participantRepository = participantRepository;
        this.evaluator = evaluator;
        this.submissionQueue = submissionQueue;
        this.submissionTracker = submissionTracker;
        this.solvedProblemTracker = solvedProblemTracker;
        this.submissionHistory = submissionHistory;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public SubmissionResponse submit(User user, SubmissionRequest request) {
        Problem problem = problemRepository.findById(request.problemId())
                .orElseThrow(() -> new ResourceNotFoundException("Problem " + request.problemId() + " was not found"));
        Contest contest = null;
        if (request.contestId() != null) {
            contest = contestRepository.findById(request.contestId())
                    .orElseThrow(() -> new ResourceNotFoundException("Contest " + request.contestId() + " was not found"));
            if (!participantRepository.existsByContest_IdAndUser_Id(contest.getId(), user.getId())) {
                throw new ContestRuleViolationException("Register for this contest before submitting a contest solution");
            }
            if (contest.getProblems().stream().noneMatch(associated -> associated.getId().equals(problem.getId()))) {
                throw new ContestRuleViolationException("This problem is not associated with the contest");
            }
        }
        Submission submission = new Submission();
        submission.setUser(user);
        submission.setProblem(problem);
        submission.setContest(contest);
        submission.setSourceCode(request.sourceCode());
        submission.setLanguage("JAVA");
        submission.setStatus(SubmissionStatus.PENDING.name());
        submission = submissionRepository.saveAndFlush(submission);

        submissionTracker.update(submission.getId(), SubmissionStatus.PENDING);
        Long queuedId = submissionQueue.enqueueAndDequeue(submission.getId())
                .orElseThrow(() -> new IllegalStateException("Submission queue unexpectedly returned no work"));
        Submission queuedSubmission = submissionRepository.findByIdAndUser_Id(queuedId, user.getId())
                .orElseThrow(() -> new IllegalStateException("Queued submission is unavailable"));

        EvaluationResult result;
        try {
            result = evaluator.evaluate(problem, queuedSubmission.getSourceCode());
        } catch (RuntimeException evaluationError) {
            result = new EvaluationResult(SubmissionStatus.RUNTIME_ERROR, 0, 0, "PREDEFINED_REFERENCE_ONLY",
                    "The controlled evaluator encountered an error.", List.of());
        }
        queuedSubmission.setStatus(result.status().name());
        queuedSubmission.setExecutionTimeMs(result.executionTimeMs());
        queuedSubmission.setScore(result.score());
        queuedSubmission.setEvaluationDetails(serialize(result));
        Submission saved = submissionRepository.saveAndFlush(queuedSubmission);

        submissionTracker.update(saved.getId(), result.status());
        submissionHistory.record(user.getId(), saved.getId());
        if (result.status() == SubmissionStatus.ACCEPTED) {
            solvedProblemTracker.markSolved(user.getId(), problem.getId());
        }
        return SubmissionResponse.from(saved, result);
    }

    @Transactional(readOnly = true)
    public SubmissionResponse get(long submissionId, long userId) {
        Submission submission = findOwned(submissionId, userId);
        return SubmissionResponse.from(submission, deserialize(submission));
    }

    @Transactional(readOnly = true)
    public List<SubmissionSummaryResponse> mySubmissions(long userId) {
        List<SubmissionSummaryResponse> responses = submissionRepository.findHistoryByUserId(userId).stream()
                .map(view -> new SubmissionSummaryResponse(view.getId(), view.getProblemId(), view.getProblemTitle(),
                        view.getLanguage(), view.getStatus(), view.getExecutionTimeMs(), view.getScore(), view.getSubmittedAt())).toList();
        return SubmissionSorter.bySummaryDate(responses);
    }

    @Transactional(readOnly = true)
    public List<SubmissionSummaryResponse> forProblem(long problemId, long userId) {
        if (!problemRepository.existsById(problemId)) {
            throw new ResourceNotFoundException("Problem " + problemId + " was not found");
        }
        List<SubmissionSummaryResponse> responses = submissionRepository.findHistoryByUserIdAndProblemId(userId, problemId).stream()
                .map(view -> new SubmissionSummaryResponse(view.getId(), view.getProblemId(), view.getProblemTitle(),
                        view.getLanguage(), view.getStatus(), view.getExecutionTimeMs(), view.getScore(), view.getSubmittedAt())).toList();
        return SubmissionSorter.bySummaryDate(responses);
    }

    @Transactional(readOnly = true)
    public SubmissionResultResponse result(long submissionId, long userId) {
        Submission submission = findOwned(submissionId, userId);
        return new SubmissionResultResponse(submission.getId(), submission.getStatus(), submission.getScore(),
                submission.getExecutionTimeMs(), submission.getSubmittedAt(), deserialize(submission));
    }

    private Submission findOwned(long submissionId, long userId) {
        return submissionRepository.findByIdAndUser_Id(submissionId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Submission " + submissionId + " was not found"));
    }

    private String serialize(EvaluationResult result) {
        try {
            return objectMapper.writeValueAsString(result);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Could not store evaluation details", exception);
        }
    }

    private EvaluationResult deserialize(Submission submission) {
        if (submission.getEvaluationDetails() == null || submission.getEvaluationDetails().isBlank()) {
            return new EvaluationResult(SubmissionStatus.valueOf(submission.getStatus()),
                    submission.getScore() == null ? 0 : submission.getScore(),
                    submission.getExecutionTimeMs() == null ? 0 : submission.getExecutionTimeMs(),
                    "LEGACY_OR_PENDING", "No persisted test-case details are available for this submission.", List.of());
        }
        try {
            return objectMapper.readValue(submission.getEvaluationDetails(), EvaluationResult.class);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Stored evaluation details are invalid", exception);
        }
    }
}
