package com.codetracker.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "squad_membership", uniqueConstraints = @UniqueConstraint(columnNames = {"squad_id", "app_user_id"}))
@Getter
@Setter
@NoArgsConstructor
public class SquadMembership {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "squad_id")
    private Squad squad;

    @ManyToOne(optional = false)
    @JoinColumn(name = "app_user_id")
    private AppUser user;
}
