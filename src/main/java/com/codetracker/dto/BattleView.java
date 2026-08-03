package com.codetracker.dto;

import java.util.List;

/**
 * One row in the /arena "Battles" list. This is UI scaffolding for the
 * 1v1 coding-battle idea discussed but not yet built (no matchmaking, no
 * sandboxed judge, no live rounds) - see ArenaController for the mock data
 * behind this, and the README's "What's intentionally stubbed" section.
 */
public record BattleView(
        String opponentUsername,
        String opponentAvatar,
        int rounds,
        List<String> topics,
        int ratingStake,
        String status
) {
}
