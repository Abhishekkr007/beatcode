package com.codetracker.config;

import com.codetracker.model.*;
import com.codetracker.repository.AppUserRepository;
import com.codetracker.repository.ProblemSolvedRepository;
import com.codetracker.repository.SquadRepository;
import com.codetracker.service.SquadService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Seeds a few fake teammates so the Squad/leaderboard screen has something to
 * show before real multi-user auth exists. Runs once (skips if a Squad
 * already exists) and never touches the real demo user (app.demo-username).
 * Delete this class once you add real signup/invite flows - it's scaffolding,
 * not a feature.
 */
@Slf4j
@Component
public class DemoDataSeeder implements CommandLineRunner {

    private record SeedUser(String username, int streak, int longestStreak, int solvedCount) {
    }

    private static final List<SeedUser> SEED_USERS = List.of(
            new SeedUser("priya.codes", 18, 22, 42),
            new SeedUser("rohan_dev", 9, 15, 37),
            new SeedUser("arjun.exe", 3, 6, 19)
    );

    private final AppUserRepository userRepo;
    private final ProblemSolvedRepository problemRepo;
    private final SquadRepository squadRepo;
    private final SquadService squadService;

    public DemoDataSeeder(AppUserRepository userRepo, ProblemSolvedRepository problemRepo,
                           SquadRepository squadRepo, SquadService squadService) {
        this.userRepo = userRepo;
        this.problemRepo = problemRepo;
        this.squadRepo = squadRepo;
        this.squadService = squadService;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!squadRepo.findAll().isEmpty()) {
            return; // already seeded
        }
        log.info("Seeding demo squad + teammates for the leaderboard...");

        Squad squad = squadService.getOrCreateDefaultSquad();
        Topic[] topics = Topic.values();

        for (SeedUser seed : SEED_USERS) {
            AppUser user = new AppUser();
            user.setUsername(seed.username());
            user.setDailyGoalCount(3);
            user.setCurrentStreak(seed.streak());
            user.setLongestStreak(seed.longestStreak());
            user = userRepo.save(user);

            for (int i = 0; i < seed.solvedCount(); i++) {
                ProblemSolved p = new ProblemSolved();
                p.setUser(user);
                p.setPlatform(i % 2 == 0 ? Platform.LEETCODE : Platform.CODEFORCES);
                p.setProblemKey(seed.username() + "-seed-" + i);
                p.setProblemName("Practice Problem #" + (i + 1));
                p.setPrimaryTopic(topics[i % topics.length]);
                p.setRawTags("seed-data");
                LocalDateTime solvedAt = LocalDateTime.now().minusDays(i % 10).withHour(10 + (i % 12));
                p.setSolvedAt(solvedAt);
                p.setSolvedDate(solvedAt.toLocalDate());
                problemRepo.save(p);
            }

            squadService.ensureMember(user, squad);
        }
    }
}
