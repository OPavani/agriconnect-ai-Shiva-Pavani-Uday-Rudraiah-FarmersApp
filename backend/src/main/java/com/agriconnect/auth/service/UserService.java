package com.agriconnect.auth.service;

import com.agriconnect.auth.dto.UpdateUserRequest;
import com.agriconnect.auth.dto.UserResponse;
import com.agriconnect.auth.entity.User;
import com.agriconnect.auth.entity.UserRole;
import com.agriconnect.auth.repository.UserRepository;
import com.agriconnect.auth.repository.UserRoleRepository;
import com.agriconnect.common.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final FarmerProfileLookup farmerProfileLookup;

    public UserService(UserRepository userRepository,
                       UserRoleRepository userRoleRepository,
                       FarmerProfileLookup farmerProfileLookup) {
        this.userRepository = userRepository;
        this.userRoleRepository = userRoleRepository;
        this.farmerProfileLookup = farmerProfileLookup;
    }

    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(UUID userId) {
        User user = findActiveUser(userId);
        return toResponse(user);
    }

    @Transactional
    public UserResponse updateCurrentUser(UUID userId, UpdateUserRequest request) {
        User user = findActiveUser(userId);
        if (request.fullName() != null && !request.fullName().isBlank()) {
            user.setFullName(request.fullName().trim());
        }
        if (request.email() != null) {
            user.setEmail(request.email().isBlank() ? null : request.email().trim().toLowerCase());
        }
        if (request.preferredLanguage() != null) {
            user.setPreferredLanguage(request.preferredLanguage());
        }
        return toResponse(userRepository.save(user));
    }

    public User findActiveUser(UUID userId) {
        return userRepository.findByIdAndDeletedAtIsNull(userId)
                .orElseThrow(() -> new ResourceNotFoundException("USER_NOT_FOUND", "User not found"));
    }

    public UserResponse toResponse(User user) {
        Set<String> roles = userRoleRepository.findByUserId(user.getId()).stream()
                .map(UserRole::getRoleName)
                .map(Enum::name)
                .collect(Collectors.toSet());
        boolean profileCompleted = farmerProfileLookup.hasFarmerProfile(user.getId());
        return new UserResponse(
                user.getId(),
                user.getPhoneNumber(),
                user.getFullName(),
                user.getEmail(),
                user.getPreferredLanguage(),
                user.isPhoneVerified(),
                roles,
                profileCompleted,
                user.getLastLoginAt()
        );
    }
}
