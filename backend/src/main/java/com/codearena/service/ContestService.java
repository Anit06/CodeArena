package com.codearena.service;

import com.codearena.algorithms.ContestRegistrationQueue;
import com.codearena.algorithms.ContestRegistrationTracker;
import com.codearena.algorithms.ContestScheduler;
import com.codearena.algorithms.ContestSearch;
import com.codearena.algorithms.ContestSorter;
import com.codearena.dto.ContestParticipantResponse;
import com.codearena.dto.ContestRequest;
import com.codearena.dto.ContestResponse;
import com.codearena.entity.Contest;
import com.codearena.entity.ContestParticipant;
import com.codearena.entity.ContestStatus;
import com.codearena.entity.Problem;
import com.codearena.entity.User;
import com.codearena.exception.ContestRuleViolationException;
import com.codearena.exception.DuplicateResourceException;
import com.codearena.exception.ResourceNotFoundException;
import com.codearena.repository.ContestParticipantRepository;
import com.codearena.repository.ContestRepository;
import com.codearena.repository.ProblemRepository;
import com.codearena.repository.SubmissionRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class ContestService {
    private final ContestRepository contestRepository;
    private final ContestParticipantRepository participantRepository;
    private final ProblemRepository problemRepository;
    private final SubmissionRepository submissionRepository;
    private final ContestRegistrationTracker registrationTracker;
    private final ContestRegistrationQueue registrationQueue;
    private final ContestScheduler contestScheduler;

    public ContestService(ContestRepository contestRepository, ContestParticipantRepository participantRepository,
                          ProblemRepository problemRepository, SubmissionRepository submissionRepository,
                          ContestRegistrationTracker registrationTracker, ContestRegistrationQueue registrationQueue,
                          ContestScheduler contestScheduler) {
        this.contestRepository = contestRepository;
        this.participantRepository = participantRepository;
        this.problemRepository = problemRepository;
        this.submissionRepository = submissionRepository;
        this.registrationTracker = registrationTracker;
        this.registrationQueue = registrationQueue;
        this.contestScheduler = contestScheduler;
    }

    @Transactional(readOnly = true)
    public List<ContestResponse> list(String status, String search, String sort, Long userId) {
        List<Contest> contests = contestRepository.findAll();
        if (search != null && !search.isBlank()) contests = ContestSearch.byTitle(contests, search);
        if (status != null && !status.isBlank()) {
            String wanted = status.toUpperCase(Locale.ROOT);
            contests = contests.stream().filter(contest ->
                    ContestStatus.at(contest.getStartTime(), contest.getEndTime(), Instant.now()).name().equals(wanted)).toList();
        }
        if ("TITLE".equalsIgnoreCase(sort)) contests = ContestSorter.byTitle(contests);
        else if ("UPCOMING".equalsIgnoreCase(status)) contests = contestScheduler.orderByStartTime(contests);
        else contests = ContestSorter.byStartTime(contests);
        Set<Long> registeredIds = registeredContestIds(userId);
        return contests.stream().map(contest -> toResponse(contest, registeredIds)).toList();
    }

    @Transactional(readOnly = true)
    public ContestResponse get(long contestId, Long userId) {
        return toResponse(findContest(contestId), registeredContestIds(userId));
    }

    @Transactional
    public ContestResponse create(ContestRequest request) {
        Contest contest = new Contest();
        apply(contest, request);
        contest.setStatus(currentStatus(contest).name());
        return toResponse(contestRepository.saveAndFlush(contest), Set.of());
    }

    @Transactional
    public ContestResponse update(long contestId, ContestRequest request) {
        Contest contest = findContest(contestId);
        apply(contest, request);
        contest.setStatus(currentStatus(contest).name());
        return toResponse(contestRepository.saveAndFlush(contest), registeredContestIds(null));
    }

    @Transactional
    public void delete(long contestId) {
        Contest contest = findContest(contestId);
        if (submissionRepository.existsByContest_Id(contestId)) {
            throw new ContestRuleViolationException("A contest with submissions cannot be deleted");
        }
        participantRepository.deleteAllByContest_Id(contestId);
        contestRepository.delete(contest);
    }

    @Transactional
    public ContestParticipantResponse register(long contestId, User user) {
        Contest contest = findContest(contestId);
        Instant now = Instant.now();
        if (contest.getRegistrationDeadline() == null || !now.isBefore(contest.getRegistrationDeadline())
                || !now.isBefore(contest.getStartTime())) {
            throw new ContestRuleViolationException("Registration for this contest is closed");
        }
        if (participantRepository.existsByContest_IdAndUser_Id(contestId, user.getId())) {
            throw new DuplicateResourceException("You are already registered for this contest");
        }

        ContestParticipant participant = new ContestParticipant();
        participant.setContest(contest);
        participant.setUser(user);
        try {
            participant = participantRepository.saveAndFlush(participant);
        } catch (DataIntegrityViolationException exception) {
            throw new DuplicateResourceException("You are already registered for this contest");
        }
        Long queuedId = registrationQueue.enqueueAndDequeue(participant.getId())
                .orElseThrow(() -> new IllegalStateException("Registration queue unexpectedly returned no work"));
        ContestParticipant persisted = participantRepository.findById(queuedId)
                .orElseThrow(() -> new IllegalStateException("Queued registration is unavailable"));
        registrationTracker.markRegistered(user.getId(), contestId);
        return ContestParticipantResponse.from(persisted);
    }

    @Transactional(readOnly = true)
    public List<ContestParticipantResponse> participants(long contestId) {
        findContest(contestId);
        return participantRepository.findAllByContest_Id(contestId).stream()
                .map(ContestParticipantResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<ContestResponse> myContests(long userId) {
        List<Contest> contests = participantRepository.findAllByUser_Id(userId).stream()
                .map(ContestParticipant::getContest).toList();
        Set<Long> registered = new HashSet<>();
        contests.forEach(contest -> registered.add(contest.getId()));
        return ContestSorter.byStartTime(contests).stream().map(contest -> toResponse(contest, registered)).toList();
    }

    @Transactional
    public ContestResponse addProblem(long contestId, long problemId) {
        Contest contest = findContest(contestId);
        Problem problem = problemRepository.findById(problemId)
                .orElseThrow(() -> new ResourceNotFoundException("Problem " + problemId + " was not found"));
        if (contest.getProblems().stream().anyMatch(existing -> existing.getId().equals(problemId))) {
            throw new DuplicateResourceException("Problem is already part of this contest");
        }
        contest.addProblem(problem);
        return toResponse(contestRepository.saveAndFlush(contest), registeredContestIds(null));
    }

    @Transactional
    public ContestResponse removeProblem(long contestId, long problemId) {
        Contest contest = findContest(contestId);
        Problem problem = problemRepository.findById(problemId)
                .orElseThrow(() -> new ResourceNotFoundException("Problem " + problemId + " was not found"));
        if (contest.getProblems().stream().noneMatch(existing -> existing.getId().equals(problemId))) {
            throw new ResourceNotFoundException("Problem is not part of this contest");
        }
        contest.removeProblem(problem);
        return toResponse(contestRepository.saveAndFlush(contest), registeredContestIds(null));
    }

    private Contest findContest(long contestId) {
        return contestRepository.findById(contestId)
                .orElseThrow(() -> new ResourceNotFoundException("Contest " + contestId + " was not found"));
    }

    private void apply(Contest contest, ContestRequest request) {
        contest.setTitle(request.title().trim());
        contest.setDescription(request.description().trim());
        contest.setStartTime(request.startTime());
        contest.setEndTime(request.endTime());
        contest.setRegistrationDeadline(request.registrationDeadline());
    }

    private ContestStatus currentStatus(Contest contest) {
        return ContestStatus.at(contest.getStartTime(), contest.getEndTime(), Instant.now());
    }

    private Set<Long> registeredContestIds(Long userId) {
        return userId == null ? Set.of() : new HashSet<>(participantRepository.findContestIdsByUserId(userId));
    }

    private ContestResponse toResponse(Contest contest, Set<Long> registeredIds) {
        return ContestResponse.from(contest, participantRepository.countByContest_Id(contest.getId()),
                registeredIds.contains(contest.getId()), Instant.now());
    }
}
