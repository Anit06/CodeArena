package com.codearena;

import com.codearena.dto.SubmissionRequest;
import com.codearena.entity.Contest;
import com.codearena.entity.ContestParticipant;
import com.codearena.entity.Problem;
import com.codearena.entity.Submission;
import com.codearena.entity.User;
import com.codearena.entity.UserRole;
import com.codearena.repository.ContestParticipantRepository;
import com.codearena.repository.ContestRepository;
import com.codearena.repository.ProblemRepository;
import com.codearena.repository.SubmissionRepository;
import com.codearena.repository.UserRepository;
import com.codearena.security.JwtService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "security.jwt.secret=" + AuthIntegrationTest.TEST_SECRET)
@AutoConfigureMockMvc
class LeaderboardIntegrationTest {
    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @Autowired UserRepository userRepository;
    @Autowired ProblemRepository problemRepository;
    @Autowired ContestRepository contestRepository;
    @Autowired ContestParticipantRepository participantRepository;
    @Autowired SubmissionRepository submissionRepository;
    @Autowired PasswordEncoder passwordEncoder;
    @Autowired JwtService jwtService;
    private final List<Long> userIds = new ArrayList<>();
    private final List<Long> problemIds = new ArrayList<>();
    private final List<Long> contestIds = new ArrayList<>();
    private final List<Long> submissionIds = new ArrayList<>();

    @AfterEach
    void cleanUp() {
        submissionRepository.deleteAllById(submissionIds);
        for (Long contestId : contestIds) {
            participantRepository.findAllByContest_Id(contestId).forEach(participantRepository::delete);
            contestRepository.findById(contestId).ifPresent(contestRepository::delete);
        }
        problemIds.forEach(id -> problemRepository.findById(id).ifPresent(problemRepository::delete));
        userIds.forEach(id -> userRepository.findById(id).ifPresent(userRepository::delete));
    }

    @Test
    void globalRankingPaginationAndPrivatePerformanceAreCorrect() throws Exception {
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        User alpha = user("alpha-leader-" + suffix, UserRole.USER);
        User beta = user("beta-leader-" + suffix, UserRole.USER);
        User empty = user("empty-leader-" + suffix, UserRole.USER);
        User admin = user("admin-leader-" + suffix, UserRole.ADMIN);
        Problem one = problem("leader-one-" + suffix);
        Problem two = problem("leader-two-" + suffix);
        accepted(alpha, one);
        accepted(alpha, one);
        accepted(alpha, two);
        accepted(beta, one);
        Contest contest = contest("leader-contest-" + suffix, one);
        register(contest, alpha);

        mockMvc.perform(get("/api/leaderboard/global").param("search", suffix).param("page", "0").param("size", "1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.content[0].username").value(alpha.getUsername()))
                .andExpect(jsonPath("$.content[0].rank").value(1))
                .andExpect(jsonPath("$.content[0].acceptedSubmissionCount").value(3))
                .andExpect(jsonPath("$.content[0].solvedProblemCount").value(2));
        mockMvc.perform(get("/api/leaderboard/global/top").param("limit", "1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].username").value(alpha.getUsername()));
        mockMvc.perform(get("/api/leaderboard/global").param("size", "101"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/leaderboard/global").param("page", "-1"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/leaderboard/me")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/leaderboard/me").header("Authorization", "Bearer " + jwtService.generateToken(alpha)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.username").value(alpha.getUsername()))
                .andExpect(jsonPath("$.globalRank").value(1)).andExpect(jsonPath("$.acceptedSubmissionCount").value(3))
                .andExpect(jsonPath("$.solvedProblemCount").value(2)).andExpect(jsonPath("$.contestParticipationCount").value(1))
                .andExpect(jsonPath("$.recentAcceptedSubmissions.length()").value(3));
        mockMvc.perform(get("/api/leaderboard/users/" + beta.getId())
                        .header("Authorization", "Bearer " + jwtService.generateToken(alpha)))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/leaderboard/users/" + beta.getId())
                        .header("Authorization", "Bearer " + jwtService.generateToken(admin)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.username").value(beta.getUsername()));
        assertEquals(0, submissionRepository.findHistoryByUserId(empty.getId()).size());
    }

    @Test
    void contestRankingIncludesOnlyParticipantsAndAssociatedProblems() throws Exception {
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        User participant = user("alpha-contest-" + suffix, UserRole.USER);
        User noSolve = user("beta-contest-" + suffix, UserRole.USER);
        User outsider = user("outsider-contest-" + suffix, UserRole.USER);
        Problem associated = problem("associated-" + suffix);
        Problem secondAssociated = problem("associated-two-" + suffix);
        Problem unrelated = problem("unrelated-" + suffix);
        Contest contest = contest("ranked-contest-" + suffix, associated, secondAssociated);
        register(contest, participant);
        register(contest, noSolve);
        String participantToken = jwtService.generateToken(participant);
        String scopedSubmission = mockMvc.perform(post("/api/submissions")
                        .header("Authorization", "Bearer " + participantToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new SubmissionRequest(associated.getId(),
                                "class Solution {}", "JAVA", contest.getId()))))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long scopedSubmissionId = objectMapper.readTree(scopedSubmission).get("id").asLong();
        submissionIds.add(scopedSubmissionId);
        assertEquals(contest.getId(), submissionRepository.findById(scopedSubmissionId).orElseThrow().getContest().getId());
        mockMvc.perform(post("/api/submissions").header("Authorization", "Bearer " + jwtService.generateToken(outsider))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new SubmissionRequest(associated.getId(),
                                "class Solution {}", "JAVA", contest.getId()))))
                .andExpect(status().isConflict());
        mockMvc.perform(post("/api/submissions").header("Authorization", "Bearer " + participantToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new SubmissionRequest(unrelated.getId(),
                                "class Solution {}", "JAVA", contest.getId()))))
                .andExpect(status().isConflict());
        accepted(participant, associated, contest);
        accepted(participant, associated, contest);
        accepted(participant, unrelated, contest);
        accepted(outsider, associated, contest);

        mockMvc.perform(get("/api/leaderboard/contests/" + contest.getId()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.content[0].username").value(participant.getUsername()))
                .andExpect(jsonPath("$.content[0].acceptedSubmissionCount").value(2))
                .andExpect(jsonPath("$.content[0].solvedProblemCount").value(1))
                .andExpect(jsonPath("$.content[1].username").value(noSolve.getUsername()))
                .andExpect(jsonPath("$.content[1].acceptedSubmissionCount").value(0));
        mockMvc.perform(get("/api/leaderboard/contests/" + contest.getId()).param("search", "missing"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(0));
        mockMvc.perform(get("/api/leaderboard/contests/999999999"))
                .andExpect(status().isNotFound());
    }

    private User user(String username, UserRole role) {
        User saved = userRepository.saveAndFlush(new User(username, username + "@example.test",
                passwordEncoder.encode("Password-test-123"), role));
        userIds.add(saved.getId());
        return saved;
    }

    private Problem problem(String slug) {
        Problem problem = new Problem();
        problem.setTitle(slug);
        problem.setSlug(slug);
        problem.setDifficulty("EASY");
        problem.setCategory("Arrays");
        problem.setDescription("Leaderboard integration problem");
        problem.setConstraints("test");
        problem.setSampleInput("test");
        problem.setSampleOutput("test");
        problem.setExpectedExplanation("test");
        Problem saved = problemRepository.saveAndFlush(problem);
        problemIds.add(saved.getId());
        return saved;
    }

    private Contest contest(String title, Problem... problems) {
        Contest contest = new Contest();
        contest.setTitle(title);
        contest.setDescription("Leaderboard integration contest");
        contest.setStartTime(Instant.now().plusSeconds(3600));
        contest.setEndTime(Instant.now().plusSeconds(7200));
        contest.setRegistrationDeadline(Instant.now().plusSeconds(1800));
        for (Problem problem : problems) contest.addProblem(problem);
        Contest saved = contestRepository.saveAndFlush(contest);
        contestIds.add(saved.getId());
        return saved;
    }

    private void register(Contest contest, User user) {
        ContestParticipant participant = new ContestParticipant();
        participant.setContest(contest);
        participant.setUser(user);
        participantRepository.saveAndFlush(participant);
    }

    private void accepted(User user, Problem problem) {
        accepted(user, problem, null);
    }

    private void accepted(User user, Problem problem, Contest contest) {
        Submission submission = new Submission();
        submission.setUser(user);
        submission.setProblem(problem);
        submission.setContest(contest);
        submission.setLanguage("JAVA");
        submission.setStatus("ACCEPTED");
        submission.setSourceCode("reference");
        Submission saved = submissionRepository.saveAndFlush(submission);
        submissionIds.add(saved.getId());
    }
}
