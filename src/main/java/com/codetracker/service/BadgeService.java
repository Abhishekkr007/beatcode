package com.codetracker.service;

import com.codetracker.dto.BadgeView;
import com.codetracker.model.AppUser;
import com.codetracker.model.ProblemSolved;
import com.codetracker.model.Topic;
import com.codetracker.model.UserBadge;
import com.codetracker.repository.ProblemSolvedRepository;
import com.codetracker.repository.UserBadgeRepository;
import org.springframework.stereotype.Service;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * A small, hand-maintained badge catalog. Each badge has a rule evaluated
 * against current stats - add a new BadgeDefinition + a branch in
 * isEarned(...) to introduce a new one. Deliberately not database-driven
 * since 5-10 badges is easy to reason about as code.
 */
@Service
public class BadgeService {

    public static final List<BadgeDefinition> CATALOG = List.of(
            new BadgeDefinition("SEVEN_DAY_STREAK", "7 Day Streak", "🔥"),
            new BadgeDefinition("THIRTY_DAY_STREAK", "30 Day Streak", "⚡"),
            new BadgeDefinition("CENTURY_CLUB", "Century Club", "💯"),
            new BadgeDefinition("NIGHT_OWL", "Night Owl", "🌙"),
            new BadgeDefinition("DP_MASTER", "DP Master", "🧠")
    );

    private final ProblemSolvedRepository problemRepo;
    private final UserBadgeRepository userBadgeRepo;

    public BadgeService(ProblemSolvedRepository problemRepo, UserBadgeRepository userBadgeRepo) {
        this.problemRepo = problemRepo;
        this.userBadgeRepo = userBadgeRepo;
    }

    /** Call after a sync - persists any badges newly earned since last check. */
    public void evaluateAndPersist(AppUser user) {
        long totalSolved = problemRepo.countByUser(user);
        long dpSolved = problemRepo.countByUserAndPrimaryTopic(user, Topic.DYNAMIC_PROGRAMMING);
        boolean nightOwl = hasNightSolve(user);

        Set<String> earnedCodes = new LinkedHashSet<>();
        if (user.getCurrentStreak() >= 7 || user.getLongestStreak() >= 7) earnedCodes.add("SEVEN_DAY_STREAK");
        if (user.getCurrentStreak() >= 30 || user.getLongestStreak() >= 30) earnedCodes.add("THIRTY_DAY_STREAK");
        if (totalSolved >= 100) earnedCodes.add("CENTURY_CLUB");
        if (nightOwl) earnedCodes.add("NIGHT_OWL");
        if (dpSolved >= 10) earnedCodes.add("DP_MASTER");

        for (String code : earnedCodes) {
            if (userBadgeRepo.findByUserAndBadgeCode(user, code).isEmpty()) {
                UserBadge badge = new UserBadge();
                badge.setUser(user);
                badge.setBadgeCode(code);
                userBadgeRepo.save(badge);
            }
        }
    }

    public List<BadgeView> getBadgeViews(AppUser user) {
        Set<String> earned = userBadgeRepo.findByUser(user).stream()
                .map(UserBadge::getBadgeCode)
                .collect(java.util.stream.Collectors.toSet());

        return CATALOG.stream()
                .map(def -> new BadgeView(def.code(), def.name(), def.icon(), earned.contains(def.code())))
                .toList();
    }

    private boolean hasNightSolve(AppUser user) {
        List<ProblemSolved> all = problemRepo.findByUserOrderBySolvedAtDesc(user);
        return all.stream().anyMatch(p -> {
            int hour = p.getSolvedAt().getHour();
            return hour >= 23 || hour < 4;
        });
    }
}
