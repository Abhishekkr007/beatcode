package com.codetracker.service;

import com.codetracker.dto.LevelInfo;
import com.codetracker.model.AppUser;
import com.codetracker.repository.ProblemSolvedRepository;
import org.springframework.stereotype.Service;

/**
 * XP is deliberately simple and derived, not stored: 50 XP per accepted
 * problem, 500 XP per level. Recomputed on every dashboard load rather than
 * cached, since totalSolved is cheap to count and this avoids ever having a
 * stale level sitting in the DB.
 */
@Service
public class LevelService {

    private static final int XP_PER_PROBLEM = 50;
    private static final int XP_PER_LEVEL = 500;

    private final ProblemSolvedRepository problemRepo;

    public LevelService(ProblemSolvedRepository problemRepo) {
        this.problemRepo = problemRepo;
    }

    public LevelInfo computeLevel(AppUser user) {
        long totalSolved = problemRepo.countByUser(user);
        int totalXp = (int) (totalSolved * XP_PER_PROBLEM);

        int level = 1 + (totalXp / XP_PER_LEVEL);
        int xpIntoLevel = totalXp % XP_PER_LEVEL;
        int percent = (int) Math.round(xpIntoLevel * 100.0 / XP_PER_LEVEL);

        return new LevelInfo(level, titleFor(level), totalXp, xpIntoLevel, XP_PER_LEVEL, percent);
    }

    private String titleFor(int level) {
        if (level <= 2) return "Rookie";
        if (level <= 5) return "Debugger";
        if (level <= 9) return "Algorithm Adept";
        if (level <= 14) return "Code Wizard";
        return "Grandmaster";
    }
}
