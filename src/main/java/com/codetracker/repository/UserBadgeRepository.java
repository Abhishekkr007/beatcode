package com.codetracker.repository;

import com.codetracker.model.AppUser;
import com.codetracker.model.UserBadge;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserBadgeRepository extends JpaRepository<UserBadge, Long> {
    List<UserBadge> findByUser(AppUser user);

    Optional<UserBadge> findByUserAndBadgeCode(AppUser user, String badgeCode);
}
