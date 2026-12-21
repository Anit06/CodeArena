package com.codearena;

import com.codearena.dto.ProblemRequest;
import com.codearena.dto.SubmissionRequest;
import com.codearena.entity.Problem;
import com.codearena.entity.Submission;
import com.codearena.entity.User;
import com.codearena.entity.UserRole;
import com.codearena.repository.ProblemRepository;
import com.codearena.repository.SubmissionRepository;
import com.codearena.repository.UserRepository;
import com.codearena.security.JwtService;
import com.codearena.service.JavaSubmissionEvaluator;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "security.jwt.secret=" + AuthIntegrationTest.TEST_SECRET)
@AutoConfigureMockMvc
class SubmissionManagementIntegrationTest {
    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @Autowired ProblemRepository problemRepository;
    @Autowired SubmissionRepository submissionRepository;
    @Autowired UserRepository userRepository;
    @Autowired PasswordEncoder passwordEncoder;
    @Autowired JwtService jwtService;
    private final List<Long> createdSubmissionIds = new ArrayList<>();
    private final List<Long> createdUserIds = new ArrayList<>();
    private Long createdProblemId;

    @AfterEach
    void cleanUp() {
        createdSubmissionIds.forEach(id -> submissionRepository.findById(id).ifPresent(submissionRepository::delete));
        if (createdProblemId != null) problemRepository.findById(createdProblemId).ifPresent(problemRepository::delete);
        createdUserIds.forEach(id -> userRepository.findById(id).ifPresent(userRepository::delete));
    }

    @Test
    void submissionsAreEvaluatedAndPrivateToTheirOwner() throws Exception {
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        User owner = createUser("submitter-" + suffix);
        User other = createUser("other-" + suffix);
        String ownerToken = jwtService.generateToken(owner);
        String otherToken = jwtService.generateToken(other);
        Problem problem = createTwoSumProblem();

        SubmissionRequest acceptedRequest = new SubmissionRequest(problem.getId(),
                JavaSubmissionEvaluator.twoSumReferenceSource(), "JAVA");
        String acceptedBody = mockMvc.perform(post("/api/submissions")
                        .header("Authorization", "Bearer " + ownerToken).contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(acceptedRequest)))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.status").value("ACCEPTED"))
                .andExpect(jsonPath("$.result.testCases.length()").value(3))
                .andExpect(jsonPath("$.result.testCases[0].passed").value(true))
                .andReturn().getResponse().getContentAsString();
        long acceptedId = objectMapper.readTree(acceptedBody).get("id").asLong();
        createdSubmissionIds.add(acceptedId);

        SubmissionRequest wrongRequest = new SubmissionRequest(problem.getId(), "class Solution { }", "JAVA");
        String wrongBody = mockMvc.perform(post("/api/submissions")
                        .header("Authorization", "Bearer " + ownerToken).contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(wrongRequest)))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.status").value("WRONG_ANSWER"))
                .andExpect(jsonPath("$.result.testCases.length()").value(0))
                .andReturn().getResponse().getContentAsString();
        long wrongId = objectMapper.readTree(wrongBody).get("id").asLong();
        createdSubmissionIds.add(wrongId);

        mockMvc.perform(post("/api/submissions").header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"problemId\":999999999,\"sourceCode\":\"x\",\"language\":\"JAVA\"}"))
                .andExpect(status().isNotFound());
        mockMvc.perform(post("/api/submissions").header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"problemId\":" + problem.getId() + ",\"sourceCode\":\" \",\"language\":\"JAVA\"}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/submissions").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(acceptedRequest)))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/submissions/" + acceptedId).header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk()).andExpect(jsonPath("$.problemId").value(problem.getId()))
                .andExpect(jsonPath("$.sourceCode").isNotEmpty());
        mockMvc.perform(get("/api/submissions/" + acceptedId + "/result").header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk()).andExpect(jsonPath("$.result.status").value("ACCEPTED"));
        mockMvc.perform(get("/api/submissions/" + acceptedId).header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/submissions/" + acceptedId + "/result").header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/submissions/my").header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2));
        mockMvc.perform(get("/api/submissions/my").header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
        mockMvc.perform(get("/api/submissions/problem/" + problem.getId()).header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2));
        mockMvc.perform(get("/api/submissions/problem/" + problem.getId()).header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
    }

    private User createUser(String username) {
        User saved = userRepository.saveAndFlush(new User(username, username + "@example.test",
                passwordEncoder.encode("Password-test-123"), UserRole.USER));
        createdUserIds.add(saved.getId());
        return saved;
    }

    private Problem createTwoSumProblem() {
        Problem problem = new Problem();
        problem.setTitle("Two Sum");
        problem.setSlug("two-sum");
        problem.setDifficulty("EASY");
        problem.setCategory("Arrays");
        problem.setDescription("Find two values that add to a target.");
        problem.setConstraints("Return distinct indexes.");
        problem.setSampleInput("[2, 7], 9");
        problem.setSampleOutput("[0, 1]");
        problem.setExpectedExplanation("The two values add to the target.");
        problem.setTags(new HashSet<>(Set.of("arrays")));
        Problem saved = problemRepository.saveAndFlush(problem);
        createdProblemId = saved.getId();
        return saved;
    }
}
