package com.codetracker.controller;

import com.codetracker.dto.SquadView;
import com.codetracker.model.AppUser;
import com.codetracker.repository.AppUserRepository;
import com.codetracker.service.SquadService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class SquadController {

    private final AppUserRepository userRepository;
    private final SquadService squadService;

    @Value("${app.demo-username}")
    private String demoUsername;

    @GetMapping("/squad")
    public String squad(Model model) {
        AppUser user = userRepository.findByUsername(demoUsername)
                .orElseGet(() -> {
                    AppUser u = new AppUser();
                    u.setUsername(demoUsername);
                    return userRepository.save(u);
                });

        SquadView view = squadService.getSquadView(user);
        model.addAttribute("view", view);
        return "squad";
    }
}
