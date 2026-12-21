package com.codearena.controller;

import com.codearena.dto.AnalyticsOverviewResponse;
import com.codearena.dto.ContestAnalyticsResponse;
import com.codearena.dto.ProblemAnalyticsResponse;
import com.codearena.dto.SubmissionAnalyticsResponse;
import com.codearena.dto.UserAnalyticsResponse;
import com.codearena.service.AdminAnalyticsService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@PreAuthorize("hasRole('ADMIN')")
@RestController
@RequestMapping("/api/admin/analytics")
public class AdminAnalyticsController {
    private final AdminAnalyticsService analyticsService;

    public AdminAnalyticsController(AdminAnalyticsService analyticsService) { this.analyticsService = analyticsService; }

    @GetMapping("/overview")
    public AnalyticsOverviewResponse overview() { return analyticsService.overview(); }

    @GetMapping("/submissions")
    public SubmissionAnalyticsResponse submissions(@RequestParam(defaultValue = "30") @Min(1) @Max(365) int days) {
        return analyticsService.submissions(days);
    }

    @GetMapping("/problems")
    public ProblemAnalyticsResponse problems() { return analyticsService.problems(); }

    @GetMapping("/users")
    public UserAnalyticsResponse users() { return analyticsService.users(); }

    @GetMapping("/contests")
    public ContestAnalyticsResponse contests() { return analyticsService.contests(); }
}
