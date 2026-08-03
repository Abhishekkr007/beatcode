package com.codetracker.repository;

import com.codetracker.model.AppUser;
import com.codetracker.model.DailyProgress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface DailyProgressRepository extends JpaRepository<DailyProgress, Long> {

    Optional<DailyProgress> findByUserAndDate(AppUser user, LocalDate date);

    List<DailyProgress> findByUserOrderByDateDesc(AppUser user);
}
