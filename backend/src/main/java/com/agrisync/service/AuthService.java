package com.agrisync.service;

import com.agrisync.dto.request.AuthRequests.*;
import com.agrisync.dto.response.DomainResponses.AuthResponse;
import com.agrisync.dto.response.DomainResponses.UserProfileResponse;
import com.agrisync.entity.Role;
import com.agrisync.entity.User;
import com.agrisync.entity.UserProfile;
import com.agrisync.entity.Village;
import com.agrisync.enums.RoleName;
import com.agrisync.exception.BadRequestException;
import com.agrisync.exception.ConflictException;
import com.agrisync.exception.ForbiddenException;
import com.agrisync.exception.ResourceNotFoundException;
import com.agrisync.mapper.EntityMapper;
import com.agrisync.repository.RoleRepository;
import com.agrisync.repository.UserProfileRepository;
import com.agrisync.repository.UserRepository;
import com.agrisync.repository.VillageRepository;
import com.agrisync.security.CustomUserDetails;
import com.agrisync.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserProfileRepository userProfileRepository;
    private final VillageRepository villageRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final EntityMapper mapper;

    public AuthService(UserRepository userRepository,
                       RoleRepository roleRepository,
                       UserProfileRepository userProfileRepository,
                       VillageRepository villageRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtService jwtService,
                       EntityMapper mapper) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userProfileRepository = userProfileRepository;
        this.villageRepository = villageRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.mapper = mapper;
    }

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        if (req.role() == RoleName.ADMIN) {
            throw new ForbiddenException("Admin accounts cannot be created via public registration.");
        }
        String normalizedEmail = req.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ConflictException("An account with this email already exists.");
        }

        Role role = roleRepository.findByName(req.role())
                .orElseThrow(() -> new BadRequestException("Requested role is not configured."));

        Village village = null;
        if (req.villageId() != null) {
            village = villageRepository.findDetailedById(req.villageId())
                    .orElseThrow(() -> new ResourceNotFoundException("Selected village not found."));
        }

        User user = new User();
        user.setEmail(normalizedEmail);
        user.setPasswordHash(passwordEncoder.encode(req.password()));
        user.setRole(role);
        user.setActive(true);
        user.setSuspended(false);
        user.setLastLoginAt(Instant.now());
        User saved = userRepository.save(user);

        UserProfile profile = new UserProfile();
        profile.setUser(saved);
        profile.setFullName(req.fullName().trim());
        profile.setPhone(req.phone().trim());
        profile.setVillage(village);
        profile.setAddressLine(req.addressLine());
        profile.setOrganizationName(req.organizationName());
        profile.setPreferredLanguage("en");
        userProfileRepository.save(profile);
        saved.setProfile(profile);

        CustomUserDetails details = new CustomUserDetails(saved);
        String token = jwtService.generateToken(details);
        return new AuthResponse(token, jwtService.getExpirationMs(), mapper.toUserProfile(saved));
    }

    @Transactional
    public AuthResponse login(LoginRequest req) {
        String normalizedEmail = req.email().trim().toLowerCase();
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(normalizedEmail, req.password()));
        User user = userRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User account not found."));
        user.setLastLoginAt(Instant.now());
        userRepository.save(user);

        CustomUserDetails details = new CustomUserDetails(user);
        String token = jwtService.generateToken(details);
        return new AuthResponse(token, jwtService.getExpirationMs(), mapper.toUserProfile(user));
    }

    @Transactional
    public void logout(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        user.setTokenVersion(user.getTokenVersion() + 1);
        userRepository.save(user);
    }

    @Transactional
    public AuthResponse changePassword(Long userId, ChangePasswordRequest req) {
        User user = userRepository.findDetailedById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        if (!passwordEncoder.matches(req.currentPassword(), user.getPasswordHash())) {
            throw new BadRequestException("Current password is incorrect.");
        }
        if (passwordEncoder.matches(req.newPassword(), user.getPasswordHash())) {
            throw new BadRequestException("New password must differ from current password.");
        }
        user.setPasswordHash(passwordEncoder.encode(req.newPassword()));
        user.setTokenVersion(user.getTokenVersion() + 1);
        User saved = userRepository.save(user);

        CustomUserDetails details = new CustomUserDetails(saved);
        String newToken = jwtService.generateToken(details);
        return new AuthResponse(newToken, jwtService.getExpirationMs(), mapper.toUserProfile(saved));
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getCurrentProfile(Long userId) {
        User user = userRepository.findDetailedById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        return mapper.toUserProfile(user);
    }

    @Transactional
    public UserProfileResponse updateProfile(Long userId, UpdateProfileRequest req) {
        User user = userRepository.findDetailedById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        UserProfile profile = user.getProfile();
        if (profile == null) {
            profile = new UserProfile();
            profile.setUser(user);
            user.setProfile(profile);
        }
        profile.setFullName(req.fullName().trim());
        profile.setPhone(req.phone().trim());
        profile.setAddressLine(req.addressLine());
        profile.setOrganizationName(req.organizationName());
        if (req.preferredLanguage() != null && !req.preferredLanguage().isBlank()) {
            profile.setPreferredLanguage(req.preferredLanguage().trim());
        }
        if (req.villageId() != null) {
            Village v = villageRepository.findDetailedById(req.villageId())
                    .orElseThrow(() -> new ResourceNotFoundException("Selected village not found."));
            profile.setVillage(v);
        }
        userProfileRepository.save(profile);
        return mapper.toUserProfile(user);
    }
}
