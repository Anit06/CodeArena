package com.codearena.controller;

import com.codearena.dto.LeaderboardEntry;
import com.codearena.dto.LeaderboardPageResponse;
import com.codearena.dto.UserPerformanceResponse;
import com.codearena.entity.User;
import com.codearena.service.LeaderboardService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Validated
@RestController
@RequestMapping("/api/leaderboard")
public class LeaderboardController {
    private final LeaderboardService leaderboardService;

    public LeaderboardController(LeaderboardService leaderboardService) {
        this.leaderboardService = leaderboardService;
    }

    @GetMapping("/global")
    public LeaderboardPageResponse global(@RequestParam(defaultValue = "0") @Min(0) @Max(1_000_000) int page,
                                          @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size,
                                          @RequestParam(required = false) @Size(max = 80) String search) {
        return leaderboardService.global(page, size, search);
    }

    @GetMapping("/global/top")
    public List<LeaderboardEntry> top(@RequestParam(defaultValue = "10") @Min(1) @Max(100) int limit) {
        return leaderboardService.globalTop(limit);
    }

    @GetMapping("/contests/{contestId}")
    public LeaderboardPageResponse contest(@PathVariable @Min(1) long contestId,
                                           @RequestParam(defaultValue = "0") @Min(0) @Max(1_000_000) int page,
                                           @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size,
                                           @RequestParam(required = false) @Size(max = 80) String search) {
        return leaderboardService.contest(contestId, page, size, search);
    }

    @GetMapping("/me")
    public UserPerformanceResponse me(@AuthenticationPrincipal User user) {
        return leaderboardService.performance(user.getId());
    }

    @GetMapping("/users/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public UserPerformanceResponse user(@PathVariable @Min(1) long userId) {
        return leaderboardService.performance(userId);
    }
}
