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
import com.fasterxml.jackson.databind.JsonNode;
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
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "security.jwt.secret=" + AuthIntegrationTest.TEST_SECRET)
@AutoConfigureMockMvc
class AnalyticsIntegrationTest {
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
        for (Long id : contestIds) {
            participantRepository.findAllByContest_Id(id).forEach(participantRepository::delete);
            contestRepository.findById(id).ifPresent(contestRepository::delete);
        }
        problemIds.forEach(id -> problemRepository.findById(id).ifPresent(problemRepository::delete));
        userIds.forEach(id -> userRepository.findById(id).ifPresent(userRepository::delete));
    }

    @Test
    void adminAnalyticsAggregateRowsAndRejectNonAdmins() throws Exception {
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        User admin = user("analytics-admin-" + suffix, UserRole.ADMIN);
        User participant = user("analytics-user-" + suffix, UserRole.USER);
        String adminToken = jwtService.generateToken(admin);
        String userToken = jwtService.generateToken(participant);
        JsonNode before = objectMapper.readTree(mockMvc.perform(get("/api/admin/analytics/overview")
                        .header("Authorization", "Bearer " + adminToken)).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString());
        JsonNode beforeDaily = objectMapper.readTree(mockMvc.perform(get("/api/admin/analytics/submissions")
                        .param("days", "7").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
        long todayBefore = beforeDaily.get("dailyCounts").get(6).get("submissionCount").asLong();
        JsonNode beforeDifficulties = objectMapper.readTree(mockMvc.perform(get("/api/admin/analytics/problems")
                        .header("Authorization", "Bearer " + adminToken)).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString());
        long easyBefore = difficultyCount(beforeDifficulties, "EASY");

        Problem problem = problem("analytics-problem-" + suffix, "EASY");
        Problem medium = problem("analytics-medium-" + suffix, "MEDIUM");
        Contest contest = contest("analytics-contest-" + suffix, problem);
        register(contest, participant);
        submission(participant, problem, contest, "ACCEPTED");
        submission(participant, problem, contest, "WRONG_ANSWER");
        submission(participant, problem, contest, "COMPILATION_ERROR");

        JsonNode overview = objectMapper.readTree(mockMvc.perform(get("/api/admin/analytics/overview")
                        .header("Authorization", "Bearer " + adminToken)).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString());
        assertEquals(before.get("totalUsers").asLong(), overview.get("totalUsers").asLong());
        assertEquals(before.get("totalProblems").asLong() + 2, overview.get("totalProblems").asLong());
        assertEquals(before.get("totalContests").asLong() + 1, overview.get("totalContests").asLong());
        assertEquals(before.get("totalSubmissions").asLong() + 3, overview.get("totalSubmissions").asLong());
        assertEquals(before.get("acceptedSubmissions").asLong() + 1, overview.get("acceptedSubmissions").asLong());
        assertEquals(before.get("wrongAnswers").asLong() + 1, overview.get("wrongAnswers").asLong());
        assertEquals(before.get("compilationErrors").asLong() + 1, overview.get("compilationErrors").asLong());
        double expectedRate = Math.round((overview.get("acceptedSubmissions").asLong() * 10_000.0)
                / overview.get("totalSubmissions").asLong()) / 100.0;
        assertEquals(expectedRate, overview.get("acceptanceRate").asDouble());

        JsonNode submissions = objectMapper.readTree(mockMvc.perform(get("/api/admin/analytics/submissions")
                        .param("days", "7").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
        assertEquals(todayBefore + 3, submissions.get("dailyCounts").get(6).get("submissionCount").asLong());
        assertEquals(7, submissions.get("dailyCounts").size());
        assertEquals(6, submissions.get("statusDistribution").size());

        JsonNode problemAnalytics = objectMapper.readTree(mockMvc.perform(get("/api/admin/analytics/problems")
                        .header("Authorization", "Bearer " + adminToken)).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString());
        assertEquals(easyBefore + 1, difficultyCount(problemAnalytics, "EASY"));
        assertTrue(problemAnalytics.get("difficultyDistribution").toString().contains("MEDIUM"));
        assertTrue(problemAnalytics.get("mostAttemptedProblems").toString().contains(problem.getTitle()));

        JsonNode contestAnalytics = objectMapper.readTree(mockMvc.perform(get("/api/admin/analytics/contests")
                        .header("Authorization", "Bearer " + adminToken)).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString());
        assertTrue(contestAnalytics.get("contests").toString().contains(contest.getTitle()));
        assertEquals(1, contestAnalytics.get("contests").get(0).get("participantCount").asInt());
        mockMvc.perform(get("/api/admin/analytics/users").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk()).andExpect(jsonPath("$.mostActiveUsers").isArray());
        mockMvc.perform(get("/api/admin/analytics/overview")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/admin/analytics/overview").header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/admin/analytics/submissions").param("days", "366")
                        .header("Authorization", "Bearer " + adminToken)).andExpect(status().isBadRequest());
    }

    @Test
    void dashboardShowsOnlyAuthenticatedUsersOwnStatisticsAndHandlesNoSubmissions() throws Exception {
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        User user = user("analytics-private-" + suffix, UserRole.USER);
        User empty = user("analytics-empty-" + suffix, UserRole.USER);
        Problem problem = problem("analytics-private-problem-" + suffix, "EASY");
        Contest contest = contest("analytics-private-contest-" + suffix, problem);
        register(contest, user);
        submission(user, problem, contest, "ACCEPTED");
        submission(user, problem, contest, "WRONG_ANSWER");
        submission(user, problem, contest, "COMPILATION_ERROR");

        mockMvc.perform(get("/api/dashboard/me").header("Authorization", "Bearer " + jwtService.generateToken(user)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalSubmissions").value(3))
                .andExpect(jsonPath("$.acceptedSubmissions").value(1)).andExpect(jsonPath("$.acceptanceRate").value(33.33))
                .andExpect(jsonPath("$.problemsSolved").value(1)).andExpect(jsonPath("$.contestParticipationCount").value(1))
                .andExpect(jsonPath("$.recentActivity.length()").value(3)).andExpect(jsonPath("$.email").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
        mockMvc.perform(get("/api/dashboard/me").header("Authorization", "Bearer " + jwtService.generateToken(empty)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalSubmissions").value(0))
                .andExpect(jsonPath("$.acceptedSubmissions").value(0)).andExpect(jsonPath("$.acceptanceRate").value(0))
                .andExpect(jsonPath("$.problemsSolved").value(0)).andExpect(jsonPath("$.globalRank").doesNotExist())
                .andExpect(jsonPath("$.recentActivity.length()").value(0));
        mockMvc.perform(get("/api/dashboard/me")).andExpect(status().isUnauthorized());
    }

    private long difficultyCount(JsonNode response, String difficulty) {
        for (JsonNode row : response.get("difficultyDistribution")) {
            if (row.get("difficulty").asText().equals(difficulty)) return row.get("problemCount").asLong();
        }
        return 0;
    }

    private User user(String username, UserRole role) {
        User saved = userRepository.saveAndFlush(new User(username, username + "@example.test",
                passwordEncoder.encode("Password-test-123"), role));
        userIds.add(saved.getId());
        return saved;
    }

    private Problem problem(String slug, String difficulty) {
        Problem problem = new Problem();
        problem.setTitle(slug);
        problem.setSlug(slug);
        problem.setDifficulty(difficulty);
        problem.setCategory("Analytics");
        problem.setDescription("Analytics integration problem");
        problem.setConstraints("test");
        problem.setSampleInput("test");
        problem.setSampleOutput("test");
        problem.setExpectedExplanation("test");
        Problem saved = problemRepository.saveAndFlush(problem);
        problemIds.add(saved.getId());
        return saved;
    }

    private Contest contest(String title, Problem problem) {
        Contest contest = new Contest();
        contest.setTitle(title);
        contest.setDescription("Analytics integration contest");
        contest.setStartTime(Instant.now().plusSeconds(3600));
        contest.setEndTime(Instant.now().plusSeconds(7200));
        contest.setRegistrationDeadline(Instant.now().plusSeconds(1800));
        contest.addProblem(problem);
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

    private void submission(User user, Problem problem, Contest contest, String status) {
        Submission submission = new Submission();
        submission.setUser(user);
        submission.setProblem(problem);
        submission.setContest(contest);
        submission.setLanguage("JAVA");
        submission.setStatus(status);
        submission.setSourceCode("analytics fixture");
        submissionIds.add(submissionRepository.saveAndFlush(submission).getId());
    }
}
