package com.codearena;

import com.codearena.dto.ProblemRequest;
import com.codearena.entity.Problem;
import com.codearena.entity.User;
import com.codearena.entity.UserRole;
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
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "security.jwt.secret=" + AuthIntegrationTest.TEST_SECRET)
@AutoConfigureMockMvc
class ProblemManagementIntegrationTest {
    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @Autowired ProblemRepository problemRepository;
    @Autowired UserRepository userRepository;
    @Autowired PasswordEncoder passwordEncoder;
    @Autowired JwtService jwtService;
    private final List<Long> createdProblemIds = new ArrayList<>();
    private final List<Long> createdUserIds = new ArrayList<>();

    @AfterEach
    void cleanUp() {
        createdProblemIds.forEach(id -> problemRepository.findById(id).ifPresent(problemRepository::delete));
        createdUserIds.forEach(id -> userRepository.findById(id).ifPresent(userRepository::delete));
        createdProblemIds.clear();
        createdUserIds.clear();
    }

    @Test
    void adminCanManageProblemsWhileUserCanOnlyBrowse() throws Exception {
        String unique = UUID.randomUUID().toString().substring(0, 8);
        User admin = createUser("admin-" + unique, UserRole.ADMIN);
        User user = createUser("user-" + unique, UserRole.USER);
        String adminToken = jwtService.generateToken(admin);
        String userToken = jwtService.generateToken(user);
        String title = "Array Pair " + unique;

        mockMvc.perform(get("/api/problems?page=0&size=10"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content").isArray());
        mockMvc.perform(get("/api/problems").param("search", title).param("difficulty", "EASY"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(0));

        ProblemRequest createRequest = request(title, "EASY");
        String payload = objectMapper.writeValueAsString(createRequest);
        mockMvc.perform(post("/api/problems").header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/problems").header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());

        String createdBody = mockMvc.perform(post("/api/problems").header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.title").value(title))
                .andExpect(jsonPath("$.difficulty").value("EASY"))
                .andExpect(jsonPath("$.tags.length()").value(2))
                .andReturn().getResponse().getContentAsString();
        long problemId = objectMapper.readTree(createdBody).get("id").asLong();
        createdProblemIds.add(problemId);

        mockMvc.perform(get("/api/problems").param("search", "pair " + unique).param("difficulty", "EASY"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].id").value(problemId));
        mockMvc.perform(get("/api/problems").param("difficulty", "HARD"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content").isArray());
        mockMvc.perform(get("/api/problems/" + problemId)).andExpect(status().isOk())
                .andExpect(jsonPath("$.sampleInput").value("[2, 7, 11, 15]"));

        String updatePayload = objectMapper.writeValueAsString(request("Updated Pair " + unique, "HARD"));
        mockMvc.perform(put("/api/problems/" + problemId).header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON).content(updatePayload))
                .andExpect(status().isOk()).andExpect(jsonPath("$.difficulty").value("HARD"))
                .andExpect(jsonPath("$.title").value("Updated Pair " + unique));
        mockMvc.perform(get("/api/problems").param("search", "updated pair " + unique).param("difficulty", "HARD"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(1));
        mockMvc.perform(put("/api/problems/" + problemId).header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON).content(updatePayload))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/problems/999999999")).andExpect(status().isNotFound());
        mockMvc.perform(get("/api/problems/0")).andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/problems").param("difficulty", "BEGINNER"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/problems").param("page", "-1"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(delete("/api/problems/" + problemId).header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/problems/" + problemId).header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());
        createdProblemIds.clear();
        mockMvc.perform(get("/api/problems/" + problemId)).andExpect(status().isNotFound());
    }

    private User createUser(String prefix, UserRole role) {
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        User saved = userRepository.saveAndFlush(new User(prefix + suffix, prefix + suffix + "@example.test",
                passwordEncoder.encode("Password-test-123"), role));
        createdUserIds.add(saved.getId());
        return saved;
    }

    private ProblemRequest request(String title, String difficulty) {
        return new ProblemRequest(title, "Return the index pair with the target sum.", difficulty,
                "Arrays", "Use two distinct indexes.", "[2, 7, 11, 15]", "[0, 1]",
                "The values at indexes zero and one sum to the target.", Set.of("arrays", "hashing"));
    }
}
