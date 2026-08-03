package com.codetracker.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * One row per accepted submission we've pulled from a platform. Deduplicated on
 * (user, platform, problemKey) by the fetch services so re-syncing is idempotent.
 */
@Entity
@Table(name = "problem_solved", uniqueConstraints = @UniqueConstraint(columnNames = {"app_user_id", "platform", "problem_key"}))
@Getter
@Setter
@NoArgsConstructor
public class ProblemSolved {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "app_user_id")
    private AppUser user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Platform platform;

    /** Platform-native identifier, e.g. "1987A" for Codeforces or the LeetCode slug. */
    @Column(name = "problem_key", nullable = false)
    private String problemKey;

    @Column(nullable = false)
    private String problemName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Topic primaryTopic = Topic.OTHER;

    /** Raw tags as returned by the platform, comma-separated, kept for future re-tagging. */
    private String rawTags;

    @Column(nullable = false)
    private LocalDateTime solvedAt;

    @Column(nullable = false)
    private LocalDate solvedDate;
}
