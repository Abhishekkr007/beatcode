package com.codetracker.service;

import com.codetracker.dto.DashboardView;
import com.codetracker.dto.FetchedProblem;
import com.codetracker.model.*;
import com.codetracker.repository.DailyProgressRepository;
import com.codetracker.repository.ProblemSolvedRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Orchestrates: pull fresh submissions from both platforms -> persist new ones ->
 * recompute today's DailyProgress -> recompute streak -> build the view the
 * dashboard/UI renders. This is the one class the scheduler and controllers both
 * call into, so syncing logic lives in exactly one place.
 */
@Slf4j
@Service
public class GoalService {

    private final CodeforcesService codeforcesService;
    private final LeetCodeService leetCodeService;
    private final MotivationMessageService motivationMessageService;
    private final ProblemSolvedRepository problemRepo;
    private final DailyProgressRepository progressRepo;
    private final BadgeService badgeService;
    private final LevelService levelService;

    public GoalService(CodeforcesService codeforcesService,
                        LeetCodeService leetCodeService,
                        MotivationMessageService motivationMessageService,
                        ProblemSolvedRepository problemRepo,
                        DailyProgressRepository progressRepo,
                        BadgeService badgeService,
                        LevelService levelService) {
        this.codeforcesService = codeforcesService;
        this.leetCodeService = leetCodeService;
        this.motivationMessageService = motivationMessageService;
        this.problemRepo = problemRepo;
        this.progressRepo = progressRepo;
        this.badgeService = badgeService;
        this.levelService = levelService;
    }

    @Transactional
    public void syncSubmissions(AppUser user) {
        List<FetchedProblem> fetched = new java.util.ArrayList<>();
        fetched.addAll(codeforcesService.fetchRecentAccepted(user.getCodeforcesHandle(), 100));
        fetched.addAll(leetCodeService.fetchRecentAccepted(user.getLeetcodeHandle(), 40));

        for (FetchedProblem fp : fetched) {
            boolean alreadyKnown = problemRepo
                    .findByUserAndPlatformAndProblemKey(user, fp.platform(), fp.problemKey())
                    .isPresent();
            if (alreadyKnown) continue;

            ProblemSolved row = new ProblemSolved();
            row.setUser(user);
            row.setPlatform(fp.platform());
            row.setProblemKey(fp.problemKey());
            row.setProblemName(fp.problemName());
            row.setPrimaryTopic(fp.primaryTopic());
            row.setRawTags(fp.rawTags());
            row.setSolvedAt(fp.solvedAt());
            row.setSolvedDate(fp.solvedAt().toLocalDate());
            problemRepo.save(row);
        }

        recomputeDailyProgress(user, LocalDate.now());
        recomputeStreak(user);
        badgeService.evaluateAndPersist(user);
    }

    private void recomputeDailyProgress(AppUser user, LocalDate date) {
        int solved = problemRepo.findByUserAndSolvedDate(user, date).size();
        DailyProgress progress = progressRepo.findByUserAndDate(user, date)
                .orElseGet(() -> {
                    DailyProgress dp = new DailyProgress();
                    dp.setUser(user);
                    dp.setDate(date);
                    return dp;
                });
        progress.setProblemsSolved(solved);
        progress.setGoalTarget(user.getDailyGoalCount());
        progress.setGoalMet(solved >= user.getDailyGoalCount());
        progressRepo.save(progress);
    }

    private void recomputeStreak(AppUser user) {
        LocalDate today = LocalDate.now();
        int streak = 0;
        LocalDate cursor = today;

        Optional<DailyProgress> todayProgress = progressRepo.findByUserAndDate(user, today);
        if (todayProgress.isPresent() && todayProgress.get().isGoalMet()) {
            streak++;
        }
        cursor = today.minusDays(1);

        while (true) {
            Optional<DailyProgress> dp = progressRepo.findByUserAndDate(user, cursor);
            if (dp.isPresent() && dp.get().isGoalMet()) {
                streak++;
                cursor = cursor.minusDays(1);
            } else {
                break;
            }
        }

        user.setCurrentStreak(streak);
        if (streak > user.getLongestStreak()) {
            user.setLongestStreak(streak);
        }
    }

    public DashboardView buildDashboard(AppUser user) {
        LocalDate today = LocalDate.now();
        List<ProblemSolved> todaysProblems = problemRepo.findByUserAndSolvedDate(user, today);
        int solved = todaysProblems.size();
        int goal = user.getDailyGoalCount();
        boolean met = solved >= goal;
        int percent = goal <= 0 ? 100 : Math.min(100, (int) Math.round(solved * 100.0 / goal));

        LocalDate weekAgo = today.minusDays(6);
        Map<Topic, Long> topicBreakdown = problemRepo.findByUserAndSolvedDateBetween(user, weekAgo, today)
                .stream()
                .collect(Collectors.groupingBy(ProblemSolved::getPrimaryTopic, Collectors.counting()));

        String message = motivationMessageService.messageFor(solved, goal);
        long totalSolved = problemRepo.countByUser(user);

        return new DashboardView(solved, goal, met, percent, user.getCurrentStreak(),
                user.getLongestStreak(), message, todaysProblems, topicBreakdown,
                levelService.computeLevel(user), badgeService.getBadgeViews(user), totalSolved);
    }
}
