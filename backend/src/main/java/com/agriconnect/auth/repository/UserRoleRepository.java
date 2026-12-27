package com.agriconnect.auth.repository;

import com.agriconnect.auth.entity.RoleType;
import com.agriconnect.auth.entity.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface UserRoleRepository extends JpaRepository<UserRole, UUID> {
    List<UserRole> findByUserId(UUID userId);
    boolean existsByUserIdAndRoleName(UUID userId, RoleType roleName);
}
