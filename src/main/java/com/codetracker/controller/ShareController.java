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

/**
 * The share "artifact" - styled as a 9:16 story card, matching the moment
 * Duolingo actually engineers for virality (see README). No image generation
 * yet, so this is screenshot-to-share for now; a follow-up could render this
 * server-side to a PNG (e.g. via html2canvas client-side, or a Java image lib)
 * for an actual downloadable file.
 */
@Controller
@RequiredArgsConstructor
public class ShareController {

    private final AppUserRepository userRepository;
    private final GoalService goalService;
    private final SquadService squadService;

    @Value("${app.demo-username}")
    private String demoUsername;

    @GetMapping("/share")
    public String share(Model model) {
        AppUser user = userRepository.findByUsername(demoUsername)
                .orElseGet(() -> {
                    AppUser u = new AppUser();
                    u.setUsername(demoUsername);
                    return userRepository.save(u);
                });

        DashboardView dashboard = goalService.buildDashboard(user);
        SquadView squad = squadService.getSquadView(user);
        int rank = squad.leaderboard().stream()
                .filter(e -> e.you())
                .findFirst()
                .map(e -> e.rank())
                .orElse(squad.leaderboard().size());

        model.addAttribute("view", dashboard);
        model.addAttribute("rank", rank);
        return "share";
    }
}
