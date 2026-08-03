package com.codetracker.controller;

import com.codetracker.dto.BattleView;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

/**
 * Serves /arena - a UI preview of the "1v1 coding battle" idea (fight a
 * squadmate on a shared set of problems, faster/more-correct solver wins,
 * winner gains rating). This is intentionally a MOCKUP: the battles below
 * are hardcoded, not persisted, and nothing here actually runs a match -
 * there's no matchmaking, no sandboxed judge (Judge0/Piston), no live
 * rounds. Real implementation is still on the "What's intentionally
 * stubbed" list in the README. This controller exists so the visual design
 * (mascot, battle-list layout) has somewhere to live and be iterated on
 * before the backend gets built.
 */
@Controller
public class ArenaController {

    @GetMapping("/arena")
    public String arena(Model model) {
        model.addAttribute("battles", mockBattles());
        return "arena";
    }

    private List<BattleView> mockBattles() {
        return List.of(
                new BattleView("priya.codes", "🦊", 3,
                        List.of("DYNAMIC_PROGRAMMING", "GREEDY", "ARRAYS"), 40, "LIVE"),
                new BattleView("rohan_dev", "🐼", 5,
                        List.of("GRAPHS", "TREES"), 60, "OPEN"),
                new BattleView("arjun.exe", "🐺", 1,
                        List.of("BINARY_SEARCH"), 20, "OPEN"),
                new BattleView("priya.codes", "🦊", 3,
                        List.of("STRINGS", "HASHING", "TWO_POINTERS"), 40, "FINISHED")
        );
    }
}
