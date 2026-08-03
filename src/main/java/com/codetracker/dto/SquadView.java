package com.codetracker.dto;

import java.util.List;

public record SquadView(
        String name,
        String goalDescription,
        int targetCount,
        int progressCount,
        int percent,
        List<LeaderboardEntry> leaderboard
) {
}
