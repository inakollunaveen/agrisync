package com.agrisync.dto.response;

import com.agrisync.enums.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public final class DomainResponses {
    private DomainResponses() {}

    public record AuthResponse(
            String token,
            long expiresInMs,
            UserProfileResponse user
    ) {}

    public record UserProfileResponse(
            Long id,
            String email,
            RoleName role,
            boolean active,
            boolean suspended,
            String fullName,
            String phone,
            Long villageId,
            String villageName,
            String districtName,
            String stateName,
            String addressLine,
            String organizationName,
            String preferredLanguage,
            Instant lastLoginAt,
            Instant createdAt
    ) {}

    public record StateResponse(Long id, String name, String code) {}
    public record DistrictResponse(Long id, Long stateId, String name) {}
    public record MandalResponse(Long id, Long districtId, String name) {}

    public record VillageResponse(
            Long id,
            Long mandalId,
            String mandalName,
            Long districtId,
            String districtName,
            Long stateId,
            String stateName,
            String name,
            BigDecimal latitude,
            BigDecimal longitude,
            RoadAccessibility roadAccessibility,
            String pincode
    ) {}

    public record ConnectivityResponse(
            Long id,
            Long fromVillageId,
            String fromVillageName,
            Long toVillageId,
            String toVillageName,
            boolean connected,
            String roadType,
            boolean heavyMachineryAccessible,
            BigDecimal maxVehicleWeightKg,
            String notes
    ) {}

    public record RouteDistanceResponse(
            Long fromVillageId,
            String fromVillageName,
            Long toVillageId,
            String toVillageName,
            BigDecimal distanceKm,
            BigDecimal durationMinutes,
            boolean cached,
            String provider
    ) {}

    public record MarketResponse(
            Long id,
            String name,
            Long villageId,
            String villageName,
            String districtName,
            String marketType,
            String address,
            BigDecimal latitude,
            BigDecimal longitude,
            String operatingHours,
            boolean active
    ) {}

    public record FarmResponse(
            Long id,
            Long farmerId,
            String farmerName,
            String farmName,
            String cropType,
            BigDecimal acreage,
            Long villageId,
            String villageName,
            String mandalName,
            String districtName,
            RoadAccessibility roadAccessibility,
            String surveyNumber,
            String soilType,
            String irrigationSource,
            boolean sharingAllowed,
            String notes,
            Instant createdAt
    ) {}

    public record NearbyFarmResponse(
            Long farmId,
            Long farmerId,
            String farmerName,
            String farmName,
            String cropType,
            BigDecimal acreage,
            String villageName,
            BigDecimal roadDistanceKm,
            BigDecimal durationMinutes,
            RoadAccessibility roadAccessibility
    ) {}

    public record AvailabilityWindowResponse(
            Long id,
            LocalDate availableFrom,
            LocalDate availableTo,
            boolean booked,
            String notes
    ) {}

    public record MachineryResponse(
            Long id,
            Long ownerId,
            String ownerName,
            String name,
            MachineryType machineryType,
            String brandModel,
            String registrationNumber,
            BigDecimal workingCapacityAcresPerHour,
            BigDecimal pricePerUnit,
            PricingUnit pricingUnit,
            BigDecimal mobilizationCharge,
            Long villageId,
            String villageName,
            String districtName,
            List<String> compatibleCrops,
            String description,
            VerificationStatus verificationStatus,
            String verificationNotes,
            boolean active,
            Instant createdAt
    ) {}

    public record VehicleResponse(
            Long id,
            Long ownerId,
            String ownerName,
            String registrationNumber,
            VehicleType vehicleType,
            String brandModel,
            BigDecimal payloadCapacityKg,
            BigDecimal perTripCharge,
            Long baseVillageId,
            String baseVillageName,
            String districtName,
            VerificationStatus verificationStatus,
            String verificationNotes,
            boolean active,
            Instant createdAt
    ) {}

    public record MachineryRequestResponse(
            Long id,
            Long farmerId,
            String farmerName,
            Long farmId,
            String farmName,
            String villageName,
            MachineryType machineryType,
            String cropType,
            BigDecimal acreage,
            LocalDate preferredStartDate,
            LocalDate preferredEndDate,
            LocalDate deadlineDate,
            boolean sharingAllowed,
            RequestStatus status,
            String notes,
            Instant createdAt
    ) {}

    public record TransportRequestResponse(
            Long id,
            Long farmerId,
            String farmerName,
            Long farmId,
            String farmName,
            String villageName,
            Long marketId,
            String marketName,
            String produceType,
            BigDecimal weightKg,
            LocalDate pickupDate,
            LocalDate deliveryDeadline,
            boolean sharingAllowed,
            RequestStatus status,
            String notes,
            Instant createdAt
    ) {}

    public record MachineryMatchCandidateResponse(
            Long machineryId,
            String machineryName,
            MachineryType machineryType,
            String ownerName,
            String villageName,
            BigDecimal roadDistanceKm,
            BigDecimal durationMinutes,
            BigDecimal estimatedHours,
            BigDecimal rentalCost,
            BigDecimal mobilizationCost,
            BigDecimal totalEstimatedCost,
            List<Long> compatibleNearbyRequestIds
    ) {}

    public record CooperativeParticipantResponse(
            Long id,
            Long farmerId,
            String farmerName,
            Long farmId,
            String farmName,
            String villageName,
            int sequenceOrder,
            BigDecimal acreageShare,
            BigDecimal weightShareKg,
            BigDecimal scheduledHours,
            Instant scheduledStartAt,
            Instant scheduledEndAt,
            BigDecimal allocatedCost,
            BigDecimal soloEstimatedCost,
            BigDecimal estimatedSavings,
            BigDecimal distanceKm
    ) {}

    public record CooperativeProposalResponse(
            Long id,
            String proposalCode,
            ProposalType proposalType,
            Long machineryId,
            String machineryName,
            Long vehicleId,
            String vehicleRegistration,
            Long marketId,
            String marketName,
            LocalDate scheduledStartDate,
            LocalDate scheduledEndDate,
            BigDecimal totalAcreage,
            BigDecimal totalWorkingHours,
            BigDecimal totalCargoWeightKg,
            BigDecimal vehicleCapacityKg,
            BigDecimal remainingCapacityKg,
            BigDecimal utilizationPercent,
            BigDecimal rentalCost,
            BigDecimal mobilizationCost,
            BigDecimal transportCost,
            BigDecimal totalCost,
            BigDecimal soloBaselineCost,
            BigDecimal estimatedSavings,
            BookingStatus status,
            Instant expiresAt,
            List<CooperativeParticipantResponse> participants,
            Instant createdAt
    ) {}

    public record TransportPickupAllocationResponse(
            Long requestId,
            Long farmerId,
            String farmerName,
            Long farmId,
            String farmName,
            String villageName,
            String produceType,
            BigDecimal weightKg,
            int pickupSequence,
            BigDecimal costShare,
            BigDecimal soloEstimatedCost,
            BigDecimal estimatedSavings
    ) {}

    public record TransportTripPlanResponse(
            Long vehicleId,
            String vehicleRegistration,
            String vehicleType,
            Long marketId,
            String marketName,
            BigDecimal vehicleCapacityKg,
            BigDecimal totalCargoWeightKg,
            BigDecimal remainingCapacityKg,
            BigDecimal utilizationPercent,
            BigDecimal vehicleTripCost,
            BigDecimal soloBaselineCost,
            BigDecimal totalSavings,
            List<TransportPickupAllocationResponse> pickups
    ) {}

    public record BookingApprovalResponse(
            Long id,
            Long userId,
            String userName,
            String approverRole,
            ApprovalStatus status,
            String remarks,
            Instant respondedAt
    ) {}

    public record BookingCostBreakdownResponse(
            Long id,
            Long farmerId,
            String farmerName,
            Long farmId,
            String farmName,
            String lineItemType,
            String description,
            BigDecimal quantity,
            BigDecimal unitRate,
            BigDecimal amount
    ) {}

    public record BookingStatusHistoryResponse(
            Long id,
            BookingStatus fromStatus,
            BookingStatus toStatus,
            String changedByName,
            String reason,
            Instant createdAt
    ) {}

    public record BookingResponse(
            Long id,
            String bookingCode,
            ProposalType bookingType,
            Long proposalId,
            Long machineryId,
            String machineryName,
            Long vehicleId,
            String vehicleRegistration,
            Long resourceOwnerId,
            String resourceOwnerName,
            LocalDate startDate,
            LocalDate endDate,
            BookingStatus status,
            BigDecimal totalCost,
            BigDecimal estimatedSavings,
            String notes,
            Instant expiresAt,
            List<BookingApprovalResponse> approvals,
            List<BookingCostBreakdownResponse> costBreakdowns,
            List<BookingStatusHistoryResponse> statusHistory,
            Instant createdAt
    ) {}

    public record NotificationResponse(
            Long id,
            String title,
            String message,
            NotificationType notificationType,
            String referenceType,
            Long referenceId,
            boolean read,
            Instant readAt,
            Instant createdAt
    ) {}

    public record ReviewResponse(
            Long id,
            Long bookingId,
            String bookingCode,
            Long reviewerId,
            String reviewerName,
            Long revieweeId,
            Long machineryId,
            Long vehicleId,
            int rating,
            String comment,
            Instant createdAt
    ) {}

    public record ComplaintResponse(
            Long id,
            Long raisedByUserId,
            String raisedByName,
            Long againstUserId,
            String againstUserName,
            Long bookingId,
            String bookingCode,
            String subject,
            String description,
            ComplaintPriority priority,
            ComplaintStatus status,
            String adminResolutionNotes,
            String resolvedByName,
            Instant resolvedAt,
            Instant createdAt
    ) {}

    public record FarmerDashboardStats(
            long totalFarms,
            long openMachineryRequests,
            long openTransportRequests,
            long pendingApprovals,
            BigDecimal totalConfirmedSpend,
            BigDecimal totalConfirmedSavings,
            long unreadNotifications
    ) {}

    public record OwnerDashboardStats(
            long totalResources,
            long verifiedResources,
            long pendingVerificationResources,
            long pendingBookingRequests,
            long completedBookings,
            BigDecimal totalEarnings,
            double averageRating,
            long unreadNotifications
    ) {}

    public record AdminDashboardStats(
            long totalUsers,
            long totalFarmers,
            long totalMachineryOwners,
            long totalVehicleOwners,
            long pendingMachineryVerifications,
            long pendingVehicleVerifications,
            long activeBookings,
            long completedBookings,
            long openComplaints,
            BigDecimal totalPlatformSavings
    ) {}
}
