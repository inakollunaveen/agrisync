package com.agrisync.service;

import com.agrisync.dto.request.DomainRequests.UserStatusUpdateRequest;
import com.agrisync.dto.request.DomainRequests.VerificationDecisionRequest;
import com.agrisync.dto.response.DomainResponses.*;
import com.agrisync.dto.response.PagedResponse;
import com.agrisync.entity.Machinery;
import com.agrisync.entity.User;
import com.agrisync.entity.Vehicle;
import com.agrisync.enums.NotificationType;
import com.agrisync.enums.RoleName;
import com.agrisync.enums.VerificationStatus;
import com.agrisync.exception.ResourceNotFoundException;
import com.agrisync.mapper.EntityMapper;
import com.agrisync.notification.NotificationService;
import com.agrisync.repository.MachineryRepository;
import com.agrisync.repository.UserRepository;
import com.agrisync.repository.VehicleRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Service
public class AdminService {
    private final UserRepository userRepository;
    private final MachineryRepository machineryRepository;
    private final VehicleRepository vehicleRepository;
    private final NotificationService notificationService;
    private final EntityMapper mapper;

    public AdminService(UserRepository userRepository,
                        MachineryRepository machineryRepository,
                        VehicleRepository vehicleRepository,
                        NotificationService notificationService,
                        EntityMapper mapper) {
        this.userRepository = userRepository;
        this.machineryRepository = machineryRepository;
        this.vehicleRepository = vehicleRepository;
        this.notificationService = notificationService;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public PagedResponse<UserProfileResponse> listUsers(RoleName role, String search, int page, int size) {
        String cleanSearch = (search != null && !search.isBlank()) ? search.trim() : null;
        Page<User> result = userRepository.searchUsers(role, cleanSearch,
                PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100), Sort.by("createdAt").descending()));
        List<UserProfileResponse> content = result.getContent().stream().map(mapper::toUserProfile).toList();
        return new PagedResponse<>(content, result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages(), result.isLast());
    }

    @Transactional
    public UserProfileResponse updateUserStatus(Long targetUserId, UserStatusUpdateRequest req) {
        User user = userRepository.findDetailedById(targetUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        user.setActive(req.active());
        user.setSuspended(req.suspended());
        if (!req.active() || req.suspended()) {
            user.setTokenVersion(user.getTokenVersion() + 1);
        }
        return mapper.toUserProfile(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public Map<String, Object> listPendingResources() {
        List<MachineryResponse> pendingMachinery = machineryRepository
                .findByVerificationStatusAndActiveTrueOrderByCreatedAtDesc(VerificationStatus.PENDING)
                .stream().map(mapper::toMachinery).toList();
        List<VehicleResponse> pendingVehicles = vehicleRepository
                .findByVerificationStatusAndActiveTrueOrderByCreatedAtDesc(VerificationStatus.PENDING)
                .stream().map(mapper::toVehicle).toList();
        return Map.of("machinery", pendingMachinery, "vehicles", pendingVehicles);
    }

    @Transactional
    public MachineryResponse verifyMachinery(Long machineryId, Long adminId, VerificationDecisionRequest req) {
        Machinery machine = machineryRepository.findDetailedById(machineryId)
                .orElseThrow(() -> new ResourceNotFoundException("Machinery not found."));
        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new ResourceNotFoundException("Admin not found."));
        machine.setVerificationStatus(req.status());
        machine.setVerificationNotes(req.notes());
        machine.setVerifiedBy(admin);
        machine.setVerifiedAt(Instant.now());
        Machinery saved = machineryRepository.save(machine);
        notificationService.send(
                saved.getOwner(),
                "Machinery Verification: " + saved.getName(),
                "Status updated to " + saved.getVerificationStatus() + (req.notes() != null ? ". " + req.notes() : "."),
                NotificationType.VERIFICATION_UPDATED,
                "MACHINERY",
                saved.getId()
        );
        return mapper.toMachinery(saved);
    }

    @Transactional
    public VehicleResponse verifyVehicle(Long vehicleId, Long adminId, VerificationDecisionRequest req) {
        Vehicle vehicle = vehicleRepository.findDetailedById(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found."));
        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new ResourceNotFoundException("Admin not found."));
        vehicle.setVerificationStatus(req.status());
        vehicle.setVerificationNotes(req.notes());
        vehicle.setVerifiedBy(admin);
        vehicle.setVerifiedAt(Instant.now());
        Vehicle saved = vehicleRepository.save(vehicle);
        notificationService.send(
                saved.getOwner(),
                "Vehicle Verification: " + saved.getRegistrationNumber(),
                "Status updated to " + saved.getVerificationStatus() + (req.notes() != null ? ". " + req.notes() : "."),
                NotificationType.VERIFICATION_UPDATED,
                "VEHICLE",
                saved.getId()
        );
        return mapper.toVehicle(saved);
    }
}
