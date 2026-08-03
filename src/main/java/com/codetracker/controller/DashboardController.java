package com.codetracker.controller;

import com.codetracker.dto.DashboardView;
import com.codetracker.dto.SquadView;
import com.codetracker.model.AppUser;
import com.codetracker.repository.AppUserRepository;
import com.codetracker.service.GoalService;
import com.codetracker.service.SquadService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * Single-user mode for now: everything hangs off one demo user (see
 * app.demo-username in application.yml). Swap getOrCreateDemoUser() for real
 * session-based auth once you add multi-user support - nothing else here
 * should need to change, since it's all keyed off AppUser already.
 */
@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final AppUserRepository userRepository;
    private final GoalService goalService;
    private final SquadService squadService;

    @Value("${app.demo-username}")
    private String demoUsername;

    @Value("${app.default-daily-goal}")
    private int defaultDailyGoal;

    @GetMapping("/")
    public String dashboard(Model model) {
        AppUser user = getOrCreateDemoUser();

        if (isBlank(user.getCodeforcesHandle()) && isBlank(user.getLeetcodeHandle())) {
            return "redirect:/setup";
        }

        goalService.syncSubmissions(user);
        userRepository.save(user);
        DashboardView view = goalService.buildDashboard(user);
        SquadView squad = squadService.getSquadView(user);

        model.addAttribute("user", user);
        model.addAttribute("view", view);
        model.addAttribute("squad", squad);
        return "dashboard";
    }

    @PostMapping("/sync")
    public String manualSync() {
        AppUser user = getOrCreateDemoUser();
        goalService.syncSubmissions(user);
        userRepository.save(user);
        return "redirect:/";
    }

    private AppUser getOrCreateDemoUser() {
        return userRepository.findByUsername(demoUsername).orElseGet(() -> {
            AppUser user = new AppUser();
            user.setUsername(demoUsername);
            user.setDailyGoalCount(defaultDailyGoal);
            return userRepository.save(user);
        });
    }

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
