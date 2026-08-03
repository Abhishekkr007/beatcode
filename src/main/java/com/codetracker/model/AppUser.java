package com.codetracker.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Named AppUser (not User) to avoid colliding with the SQL reserved word / H2's built-in USER table.
 */
@Entity
@Table(name = "app_user")
@Getter
@Setter
@NoArgsConstructor
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    private String email;

    private String codeforcesHandle;

    private String leetcodeHandle;

    /** Discord or Slack incoming-webhook URL for the daily nudge. Blank = disabled. */
    private String discordWebhookUrl;

    @Column(nullable = false)
    private int dailyGoalCount = 3;

    @Column(nullable = false)
    private int currentStreak = 0;

    @Column(nullable = false)
    private int longestStreak = 0;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}
