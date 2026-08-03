package com.codetracker.dto;

import com.codetracker.model.ProblemSolved;
import com.codetracker.model.Topic;

import java.util.List;
import java.util.Map;

public record DashboardView(
        int solvedToday,
        int goal,
        boolean goalMet,
        int percentComplete,
        int currentStreak,
        int longestStreak,
        String motivationMessage,
        List<ProblemSolved> todaysProblems,
        Map<Topic, Long> last7DaysTopicBreakdown,
        LevelInfo levelInfo,
        List<BadgeView> badges,
        long totalSolved
) {
}
