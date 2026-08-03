package com.codetracker.service;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * The "Zomato-style" cute nudge copy. Pick a bucket by progress %, pick a random
 * line from that bucket so it doesn't feel robotic on day 40 of a streak.
 */
@Service
public class MotivationMessageService {

    private static final List<String> NOT_STARTED = List.of(
            "Your code is feeling lonely today. Give it some attention? 👀",
            "Zero problems so far... the streak is watching you nervously. 🔥",
            "Today's goal is still waiting at the door. Shall we let it in?",
            "A blank submissions tab is basically a blank canvas. Go make some art."
    );

    private static final List<String> IN_PROGRESS = List.of(
            "Nice start! You're warmed up, keep the momentum going. 💪",
            "Halfway-ish there. Future-you is already proud.",
            "You're closer than you think. One more problem, one more win.",
            "Good pace today - don't stop now, the finish line's close."
    );

    private static final List<String> GOAL_MET = List.of(
            "Goal smashed! Your streak just got a little more legendary. 🔥",
            "Done for today! Go touch some grass, you've earned it. 🌿",
            "Target hit. That's what consistency looks like.",
            "Boom - today's goal: complete. See you tomorrow, champion."
    );

    private static final List<String> OVERACHIEVED = List.of(
            "Show-off. We love it though. 😎",
            "You blew past your goal - absolute unit of a coding session today.",
            "Extra credit unlocked. Someone's feeling unstoppable."
    );

    public String messageFor(int solved, int goal) {
        var random = ThreadLocalRandom.current();
        if (goal <= 0) goal = 1;

        if (solved <= 0) {
            return pick(NOT_STARTED, random);
        }
        if (solved >= goal * 1.5) {
            return pick(OVERACHIEVED, random);
        }
        if (solved >= goal) {
            return pick(GOAL_MET, random);
        }
        return pick(IN_PROGRESS, random);
    }

    private String pick(List<String> options, ThreadLocalRandom random) {
        return options.get(random.nextInt(options.size()));
    }
}
