package com.codearena.controller;

import com.codearena.dto.UserDashboardResponse;
import com.codearena.entity.User;
import com.codearena.service.UserDashboardService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class UserDashboardController {
    private final UserDashboardService dashboardService;

    public UserDashboardController(UserDashboardService dashboardService) { this.dashboardService = dashboardService; }

    @GetMapping("/me")
    public UserDashboardResponse currentUser(@AuthenticationPrincipal User user) {
        return dashboardService.currentUser(user.getId());
    }
}
