package com.codetracker.dto;

public record LevelInfo(
        int level,
        String title,
        int totalXp,
        int xpIntoLevel,
        int xpForNextLevel,
        int percentToNextLevel
) {
}
