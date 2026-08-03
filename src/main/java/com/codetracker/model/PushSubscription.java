package com.codetracker.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * A stored browser Web Push subscription (see README "Web push - what's
 * left"). Storage and the /push endpoints are wired up; actually SENDING to
 * these is not implemented yet - that needs a VAPID-aware library.
 */
@Entity
@Table(name = "push_subscription", uniqueConstraints = @UniqueConstraint(columnNames = {"app_user_id", "endpoint"}))
@Getter
@Setter
@NoArgsConstructor
public class PushSubscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "app_user_id")
    private AppUser user;

    @Column(nullable = false, length = 1000)
    private String endpoint;

    @Column(nullable = false)
    private String p256dh;

    @Column(nullable = false)
    private String auth;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}
