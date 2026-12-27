package com.agriconnect.farmer.service;

import com.agriconnect.auth.entity.RoleType;
import com.agriconnect.auth.entity.User;
import com.agriconnect.auth.entity.UserRole;
import com.agriconnect.auth.repository.UserRepository;
import com.agriconnect.auth.repository.UserRoleRepository;
import com.agriconnect.auth.service.FarmerProfileLookup;
import com.agriconnect.common.audit.AuditService;
import com.agriconnect.common.exception.ConflictException;
import com.agriconnect.common.exception.ResourceNotFoundException;
import com.agriconnect.farmer.dto.FarmerProfileResponse;
import com.agriconnect.farmer.dto.FarmerRegistrationRequest;
import com.agriconnect.farmer.dto.UpdateFarmerRequest;
import com.agriconnect.farmer.entity.FarmerProfile;
import com.agriconnect.farmer.mapper.FarmerMapper;
import com.agriconnect.farmer.repository.FarmerProfileRepository;
import com.agriconnect.location.entity.Location;
import com.agriconnect.location.service.LocationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.Map;
import java.util.UUID;

@Service
public class FarmerService implements FarmerProfileLookup {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final FarmerProfileRepository farmerProfileRepository;
    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final LocationService locationService;
    private final FarmerMapper farmerMapper;
    private final AuditService auditService;

    public FarmerService(FarmerProfileRepository farmerProfileRepository,
                         UserRepository userRepository,
                         UserRoleRepository userRoleRepository,
                         LocationService locationService,
                         FarmerMapper farmerMapper,
                         AuditService auditService) {
        this.farmerProfileRepository = farmerProfileRepository;
        this.userRepository = userRepository;
        this.userRoleRepository = userRoleRepository;
        this.locationService = locationService;
        this.farmerMapper = farmerMapper;
        this.auditService = auditService;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasFarmerProfile(UUID userId) {
        return farmerProfileRepository.existsByUserIdAndDeletedAtIsNull(userId);
    }

    @Transactional
    public FarmerProfileResponse registerFarmer(UUID userId, FarmerRegistrationRequest request) {
        if (farmerProfileRepository.existsByUserIdAndDeletedAtIsNull(userId)) {
            throw new ConflictException("farmer.profile.exists", "Farmer profile already exists");
        }
        User user = userRepository.findByIdAndDeletedAtIsNull(userId)
                .orElseThrow(() -> new ResourceNotFoundException("USER_NOT_FOUND", "User not found"));

        if (!userRoleRepository.existsByUserIdAndRoleName(userId, RoleType.ROLE_FARMER)) {
            userRoleRepository.save(new UserRole(user, RoleType.ROLE_FARMER));
        }

        String lang = request.preferredLanguage() != null ? request.preferredLanguage() : "te";
        user.setFullName(request.fullName().trim());
        user.setPreferredLanguage(lang);
        userRepository.save(user);

        Location location = locationService.createOrUpdate(null, request.location());

        FarmerProfile profile = new FarmerProfile();
        profile.setUser(user);
        profile.setFarmerCode(generateFarmerCode());
        profile.setFullName(request.fullName().trim());
        profile.setPreferredLanguage(lang);
        profile.setExperienceYears(request.experienceYears());
        profile.setLocation(location);
        profile.setActive(true);

        FarmerProfile saved = farmerProfileRepository.save(profile);
        auditService.record(userId, RoleType.ROLE_FARMER.name(), "FARMER_REGISTERED",
                "farmer_profiles", saved.getId(), Map.of("farmerCode", saved.getFarmerCode()));
        return farmerMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public FarmerProfileResponse getMyProfile(UUID userId) {
        return farmerMapper.toResponse(requireByUserId(userId));
    }

    @Transactional
    public FarmerProfileResponse updateMyProfile(UUID userId, UpdateFarmerRequest request) {
        FarmerProfile profile = requireByUserId(userId);
        if (request.fullName() != null && !request.fullName().isBlank()) {
            profile.setFullName(request.fullName().trim());
            profile.getUser().setFullName(request.fullName().trim());
        }
        if (request.preferredLanguage() != null) {
            profile.setPreferredLanguage(request.preferredLanguage());
            profile.getUser().setPreferredLanguage(request.preferredLanguage());
        }
        if (request.experienceYears() != null) {
            profile.setExperienceYears(request.experienceYears());
        }
        if (request.location() != null) {
            Location updatedLoc = locationService.createOrUpdate(profile.getLocation(), request.location());
            profile.setLocation(updatedLoc);
        }
        FarmerProfile saved = farmerProfileRepository.save(profile);
        auditService.record(userId, RoleType.ROLE_FARMER.name(), "FARMER_UPDATED",
                "farmer_profiles", saved.getId(), Map.of("farmerCode", saved.getFarmerCode()));
        return farmerMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public FarmerProfile requireByUserId(UUID userId) {
        return farmerProfileRepository.findByUserIdAndDeletedAtIsNull(userId)
                .orElseThrow(() -> new ResourceNotFoundException("farmer.profile.not_found", "Farmer profile not found"));
    }

    private String generateFarmerCode() {
        int num = 100000 + RANDOM.nextInt(900000);
        return "APF-" + num;
    }
}
