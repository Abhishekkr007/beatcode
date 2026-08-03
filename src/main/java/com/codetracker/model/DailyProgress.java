package com.codetracker.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * One row per user per calendar day. Recomputed whenever we sync new submissions,
 * so it's a materialized view over ProblemSolved rather than a separate source of truth.
 */
@Entity
@Table(name = "daily_progress", uniqueConstraints = @UniqueConstraint(columnNames = {"app_user_id", "progress_date"}))
@Getter
@Setter
@NoArgsConstructor
public class DailyProgress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "app_user_id")
    private AppUser user;

    @Column(name = "progress_date", nullable = false)
    private LocalDate date;

    @Column(nullable = false)
    private int problemsSolved = 0;

    @Column(nullable = false)
    private int goalTarget;

    @Column(nullable = false)
    private boolean goalMet = false;
}
