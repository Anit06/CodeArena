package com.codearena;

import com.codearena.dto.ContestRequest;
import com.codearena.entity.Contest;
import com.codearena.entity.ContestParticipant;
import com.codearena.entity.Problem;
import com.codearena.entity.User;
import com.codearena.entity.UserRole;
import com.codearena.repository.ContestParticipantRepository;
import com.codearena.repository.ContestRepository;
import com.codearena.repository.ProblemRepository;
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
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(properties = "security.jwt.secret=" + AuthIntegrationTest.TEST_SECRET)
@AutoConfigureMockMvc
class ContestManagementIntegrationTest {
    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @Autowired ContestRepository contestRepository;
    @Autowired ContestParticipantRepository participantRepository;
    @Autowired ProblemRepository problemRepository;
    @Autowired UserRepository userRepository;
    @Autowired PasswordEncoder passwordEncoder;
    @Autowired JwtService jwtService;
    @Autowired JdbcTemplate jdbcTemplate;
    private final List<Long> contestIds = new ArrayList<>();
    private final List<Long> userIds = new ArrayList<>();
    private Long problemId;

    @Test
    void existingContestMappingsAndUniqueRegistrationIndexArePresent() {
        Long contestColumns = jdbcTemplate.queryForObject("select count(*) from information_schema.columns " +
                "where table_schema = database() and table_name = 'contests' " +
                "and column_name in ('starts_at', 'ends_at', 'registration_deadline')", Long.class);
        Long joinTable = jdbcTemplate.queryForObject("select count(*) from information_schema.tables " +
                "where table_schema = database() and table_name = 'contest_problems'", Long.class);
        Long registrationUniqueColumns = jdbcTemplate.queryForObject("select count(distinct column_name) " +
                "from information_schema.statistics where table_schema = database() " +
                "and table_name = 'contest_participants' and index_name = 'uk_contest_participant' " +
                "and column_name in ('contest_id', 'user_id')", Long.class);

        assertEquals(3L, contestColumns);
        assertEquals(1L, joinTable);
        assertEquals(2L, registrationUniqueColumns);
    }

    @AfterEach
    void cleanUp() {
        for (Long id : contestIds) {
            participantRepository.deleteAllByContest_Id(id);
            contestRepository.findById(id).ifPresent(contestRepository::delete);
        }
        if (problemId != null) problemRepository.findById(problemId).ifPresent(problemRepository::delete);
        userIds.forEach(id -> userRepository.findById(id).ifPresent(userRepository::delete));
    }

    @Test
    void contestManagementAndRegistrationRules() throws Exception {
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        User admin = createUser("contest-admin-" + suffix, UserRole.ADMIN);
        User user = createUser("contest-user-" + suffix, UserRole.USER);
        String adminToken = jwtService.generateToken(admin);
        String userToken = jwtService.generateToken(user);

        ContestRequest invalidDates = request("Invalid " + suffix, Instant.now().plusSeconds(5000),
                Instant.now().plusSeconds(4000), Instant.now().plusSeconds(3000));
        mockMvc.perform(post("/api/contests").header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(invalidDates)))
                .andExpect(status().isBadRequest());

        ContestRequest firstRequest = request("Beta Challenge " + suffix, Instant.now().plusSeconds(7200),
                Instant.now().plusSeconds(10_800), Instant.now().plusSeconds(3600));
        mockMvc.perform(post("/api/contests").header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(firstRequest)))
                .andExpect(status().isForbidden());
        String createdBody = mockMvc.perform(post("/api/contests").header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(firstRequest)))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.status").value("UPCOMING"))
                .andReturn().getResponse().getContentAsString();
        long contestId = objectMapper.readTree(createdBody).get("id").asLong();
        contestIds.add(contestId);
        mockMvc.perform(post("/api/contests/" + contestId + "/register"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/contests/my"))
                .andExpect(status().isUnauthorized());

        ContestRequest updateRequest = request("Alpha Challenge " + suffix, Instant.now().plusSeconds(7400),
                Instant.now().plusSeconds(11_000), Instant.now().plusSeconds(3600));
        mockMvc.perform(put("/api/contests/" + contestId).header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.title").value("Alpha Challenge " + suffix));
        mockMvc.perform(put("/api/contests/" + contestId).header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isForbidden());

        Problem problem = createProblem("Contest problem " + suffix);
        mockMvc.perform(post("/api/contests/" + contestId + "/problems/" + problem.getId())
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/contests/" + contestId + "/problems/" + problem.getId())
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk()).andExpect(jsonPath("$.problems.length()").value(1));
        mockMvc.perform(post("/api/contests/" + contestId + "/problems/" + problem.getId())
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/api/contests").param("search", "alpha challenge " + suffix)
                        .param("status", "UPCOMING").param("sort", "TITLE"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(contestId));
        mockMvc.perform(get("/api/contests/" + contestId)).andExpect(status().isOk())
                .andExpect(jsonPath("$.problems[0].id").value(problem.getId()));

        mockMvc.perform(post("/api/contests/" + contestId + "/register").header("Authorization", "Bearer " + userToken))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.username").value(user.getUsername()));
        mockMvc.perform(post("/api/contests/" + contestId + "/register").header("Authorization", "Bearer " + userToken))
                .andExpect(status().isConflict());
        mockMvc.perform(get("/api/contests/" + contestId).header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk()).andExpect(jsonPath("$.registered").value(true));
        mockMvc.perform(get("/api/contests/my").header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(contestId));
        mockMvc.perform(get("/api/contests/" + contestId + "/participants"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].username").value(user.getUsername()));
        mockMvc.perform(delete("/api/contests/" + contestId + "/problems/" + problem.getId())
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk()).andExpect(jsonPath("$.problems.length()").value(0));

        ContestRequest lateRequest = request("Late Contest " + suffix, Instant.now().plusSeconds(7200),
                Instant.now().plusSeconds(10_800), Instant.now().minusSeconds(10));
        String lateBody = mockMvc.perform(post("/api/contests").header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(lateRequest)))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long lateId = objectMapper.readTree(lateBody).get("id").asLong();
        contestIds.add(lateId);
        mockMvc.perform(post("/api/contests/" + lateId + "/register").header("Authorization", "Bearer " + userToken))
                .andExpect(status().isConflict());
        mockMvc.perform(get("/api/contests/999999999")).andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/contests/" + contestId).header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/contests/" + contestId).header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());
        contestIds.remove(contestId);
        mockMvc.perform(get("/api/contests/" + contestId)).andExpect(status().isNotFound());
    }

    private User createUser(String username, UserRole role) {
        User saved = userRepository.saveAndFlush(new User(username, username + "@example.test",
                passwordEncoder.encode("Password-test-123"), role));
        userIds.add(saved.getId());
        return saved;
    }

    private Problem createProblem(String title) {
        Problem problem = new Problem();
        problem.setTitle(title);
        problem.setSlug(title.toLowerCase().replace(' ', '-'));
        problem.setDifficulty("EASY");
        problem.setCategory("Arrays");
        problem.setDescription("Test problem description");
        problem.setConstraints("Constraints");
        problem.setSampleInput("Input");
        problem.setSampleOutput("Output");
        problem.setExpectedExplanation("Explanation");
        Problem saved = problemRepository.saveAndFlush(problem);
        problemId = saved.getId();
        return saved;
    }

    private ContestRequest request(String title, Instant start, Instant end, Instant deadline) {
        return new ContestRequest(title, "A coding contest for integration testing.", start, end, deadline);
    }
}
