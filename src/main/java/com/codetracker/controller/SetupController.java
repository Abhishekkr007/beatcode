package com.codetracker.controller;

import com.codetracker.model.AppUser;
import com.codetracker.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class SetupController {

    private final AppUserRepository userRepository;

    @Value("${app.demo-username}")
    private String demoUsername;

    @GetMapping("/setup")
    public String setupForm(Model model) {
        AppUser user = userRepository.findByUsername(demoUsername).orElseGet(() -> {
            AppUser u = new AppUser();
            u.setUsername(demoUsername);
            return u;
        });
        model.addAttribute("user", user);
        return "setup";
    }

    @PostMapping("/setup")
    public String saveSetup(@RequestParam(required = false) String codeforcesHandle,
                             @RequestParam(required = false) String leetcodeHandle,
                             @RequestParam(defaultValue = "3") int dailyGoalCount,
                             @RequestParam(required = false) String email,
                             @RequestParam(required = false) String discordWebhookUrl) {
        AppUser user = userRepository.findByUsername(demoUsername).orElseGet(() -> {
            AppUser u = new AppUser();
            u.setUsername(demoUsername);
            return u;
        });
        user.setCodeforcesHandle(blankToNull(codeforcesHandle));
        user.setLeetcodeHandle(blankToNull(leetcodeHandle));
        user.setDailyGoalCount(Math.max(1, dailyGoalCount));
        user.setEmail(blankToNull(email));
        user.setDiscordWebhookUrl(blankToNull(discordWebhookUrl));
        userRepository.save(user);
        return "redirect:/";
    }

    private String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
