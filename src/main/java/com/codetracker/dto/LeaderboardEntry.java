package com.codetracker.dto;

public record LeaderboardEntry(
        int rank,
        String username,
        int currentStreak,
        long totalSolved,
        boolean you
) {
}
