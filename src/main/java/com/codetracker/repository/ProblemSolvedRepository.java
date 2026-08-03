package com.codetracker.repository;

import com.codetracker.model.AppUser;
import com.codetracker.model.Platform;
import com.codetracker.model.ProblemSolved;
import com.codetracker.model.Topic;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ProblemSolvedRepository extends JpaRepository<ProblemSolved, Long> {

    Optional<ProblemSolved> findByUserAndPlatformAndProblemKey(AppUser user, Platform platform, String problemKey);

    List<ProblemSolved> findByUserAndSolvedDate(AppUser user, LocalDate date);

    List<ProblemSolved> findByUserOrderBySolvedAtDesc(AppUser user);

    List<ProblemSolved> findByUserAndSolvedDateBetween(AppUser user, LocalDate start, LocalDate end);

    long countByUser(AppUser user);

    long countByUserAndPrimaryTopic(AppUser user, Topic topic);
}
