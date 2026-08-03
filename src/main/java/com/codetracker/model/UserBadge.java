package com.codetracker.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_badge", uniqueConstraints = @UniqueConstraint(columnNames = {"app_user_id", "badge_code"}))
@Getter
@Setter
@NoArgsConstructor
public class UserBadge {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "app_user_id")
    private AppUser user;

    @Column(name = "badge_code", nullable = false)
    private String badgeCode;

    @Column(nullable = false)
    private LocalDateTime earnedAt = LocalDateTime.now();
}
