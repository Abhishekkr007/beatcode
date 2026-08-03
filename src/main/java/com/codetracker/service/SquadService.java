package com.codetracker.service;

import com.codetracker.dto.LeaderboardEntry;
import com.codetracker.dto.SquadView;
import com.codetracker.model.AppUser;
import com.codetracker.model.Squad;
import com.codetracker.model.SquadMembership;
import com.codetracker.repository.AppUserRepository;
import com.codetracker.repository.ProblemSolvedRepository;
import com.codetracker.repository.SquadMembershipRepository;
import com.codetracker.repository.SquadRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.Comparator;
import java.util.List;

/**
 * Single global "Demo Squad" for now - there's no invite/multi-squad flow yet
 * since that needs real auth first (see README). Every AppUser gets
 * auto-enrolled here so the Squad tab always has something to show. Swap
 * getOrCreateDefaultSquad() for real squad creation/joining once auth exists;
 * nothing else here should need to change.
 */
@Service
public class SquadService {

    private static final int WEEKLY_TARGET = 30;

    private final SquadRepository squadRepo;
    private final SquadMembershipRepository membershipRepo;
    private final AppUserRepository userRepo;
    private final ProblemSolvedRepository problemRepo;

    public SquadService(SquadRepository squadRepo, SquadMembershipRepository membershipRepo,
                         AppUserRepository userRepo, ProblemSolvedRepository problemRepo) {
        this.squadRepo = squadRepo;
        this.membershipRepo = membershipRepo;
        this.userRepo = userRepo;
        this.problemRepo = problemRepo;
    }

    @Transactional
    public Squad getOrCreateDefaultSquad() {
        List<Squad> existing = squadRepo.findAll();
        if (!existing.isEmpty()) {
            return existing.get(0);
        }
        LocalDate monday = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate sunday = monday.plusDays(6);

        Squad squad = new Squad();
        squad.setName("The Grind Squad");
        squad.setGoalDescription("Solve " + WEEKLY_TARGET + " problems together this week");
        squad.setTargetCount(WEEKLY_TARGET);
        squad.setStartDate(monday);
        squad.setEndDate(sunday);
        return squadRepo.save(squad);
    }

    @Transactional
    public void ensureMember(AppUser user, Squad squad) {
        if (membershipRepo.findByUser(user).isEmpty()) {
            SquadMembership membership = new SquadMembership();
            membership.setSquad(squad);
            membership.setUser(user);
            membershipRepo.save(membership);
        }
    }

    @Transactional
    public SquadView getSquadView(AppUser currentUser) {
        Squad squad = getOrCreateDefaultSquad();
        ensureMember(currentUser, squad);

        List<SquadMembership> members = membershipRepo.findBySquad(squad);
        int progress = members.stream()
                .mapToInt(m -> problemRepo.findByUserAndSolvedDateBetween(m.getUser(), squad.getStartDate(), squad.getEndDate()).size())
                .sum();
        int percent = squad.getTargetCount() <= 0 ? 100 : Math.min(100, (int) Math.round(progress * 100.0 / squad.getTargetCount()));

        List<LeaderboardEntry> leaderboard = buildGlobalLeaderboard(currentUser);

        return new SquadView(squad.getName(), squad.getGoalDescription(), squad.getTargetCount(), progress, percent, leaderboard);
    }

    private List<LeaderboardEntry> buildGlobalLeaderboard(AppUser currentUser) {
        List<AppUser> allUsers = userRepo.findAll();

        record Row(AppUser user, long totalSolved) {
        }

        List<Row> rows = allUsers.stream()
                .map(u -> new Row(u, problemRepo.countByUser(u)))
                .sorted(Comparator.comparingLong(Row::totalSolved).reversed())
                .toList();

        return java.util.stream.IntStream.range(0, rows.size())
                .mapToObj(i -> {
                    Row row = rows.get(i);
                    return new LeaderboardEntry(i + 1, row.user().getUsername(), row.user().getCurrentStreak(),
                            row.totalSolved(), row.user().getId().equals(currentUser.getId()));
                })
                .toList();
    }
}
