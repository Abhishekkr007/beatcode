package com.codetracker.controller;

import com.codetracker.dto.DashboardView;
import com.codetracker.model.AppUser;
import com.codetracker.repository.AppUserRepository;
import com.codetracker.service.GoalService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Thin JSON API alongside the Thymeleaf pages. The dashboard page today calls
 * GoalService directly rather than this endpoint - this exists so that when you
 * add a native app (or a separate React frontend), it has a real API to call
 * from day one instead of needing a backend rewrite.
 */
@RestController
@RequiredArgsConstructor
public class ApiController {

    private final AppUserRepository userRepository;
    private final GoalService goalService;

    @Value("${app.demo-username}")
    private String demoUsername;

    @GetMapping("/api/dashboard")
    public DashboardView dashboard() {
        AppUser user = userRepository.findByUsername(demoUsername)
                .orElseThrow(() -> new IllegalStateException("Run /setup first"));
        goalService.syncSubmissions(user);
        userRepository.save(user);
        return goalService.buildDashboard(user);
    }
}
