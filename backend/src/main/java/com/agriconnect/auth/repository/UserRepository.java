package com.agriconnect.auth.repository;

import com.agriconnect.auth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByPhoneNumberAndDeletedAtIsNull(String phoneNumber);
    Optional<User> findByIdAndDeletedAtIsNull(UUID id);
}
