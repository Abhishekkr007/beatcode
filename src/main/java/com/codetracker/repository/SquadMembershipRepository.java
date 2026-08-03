package com.codetracker.repository;

import com.codetracker.model.AppUser;
import com.codetracker.model.Squad;
import com.codetracker.model.SquadMembership;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SquadMembershipRepository extends JpaRepository<SquadMembership, Long> {
    List<SquadMembership> findBySquad(Squad squad);

    Optional<SquadMembership> findByUser(AppUser user);
}
