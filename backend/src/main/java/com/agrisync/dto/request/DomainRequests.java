package com.agrisync.dto.request;

import com.agrisync.enums.*;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public final class DomainRequests {
    private DomainRequests() {}

    public record CreateVillageRequest(
            @NotNull Long mandalId,
            @NotBlank @Size(max = 120) String name,
            @NotNull @DecimalMin("-90.0") @DecimalMax("90.0") BigDecimal latitude,
            @NotNull @DecimalMin("-180.0") @DecimalMax("180.0") BigDecimal longitude,
            @NotNull RoadAccessibility roadAccessibility,
            @Size(max = 10) String pincode
    ) {}

    public record UpsertConnectivityRequest(
            @NotNull Long fromVillageId,
            @NotNull Long toVillageId,
            boolean connected,
            @NotBlank @Size(max = 40) String roadType,
            boolean heavyMachineryAccessible,
            @DecimalMin("0.01") BigDecimal maxVehicleWeightKg,
            @Size(max = 255) String notes
    ) {}

    public record RouteDistanceRequest(
            @NotNull Long fromVillageId,
            @NotNull Long toVillageId
    ) {}

    public record CreateMarketRequest(
            @NotBlank @Size(max = 140) String name,
            @NotNull Long villageId,
            @NotBlank @Size(max = 50) String marketType,
            @NotBlank @Size(max = 255) String address,
            @NotNull @DecimalMin("-90.0") @DecimalMax("90.0") BigDecimal latitude,
            @NotNull @DecimalMin("-180.0") @DecimalMax("180.0") BigDecimal longitude,
            @Size(max = 100) String operatingHours
    ) {}

    public record FarmRequest(
            @NotBlank @Size(max = 120) String farmName,
            @NotBlank @Size(max = 80) String cropType,
            @NotNull @DecimalMin("0.01") @DecimalMax("10000.00") BigDecimal acreage,
            @NotNull Long villageId,
            @NotNull RoadAccessibility roadAccessibility,
            @Size(max = 60) String surveyNumber,
            @Size(max = 60) String soilType,
            @Size(max = 60) String irrigationSource,
            boolean sharingAllowed,
            @Size(max = 500) String notes
    ) {}

    public record MachineryUpsertRequest(
            @NotBlank @Size(max = 140) String name,
            @NotNull MachineryType machineryType,
            @Size(max = 120) String brandModel,
            @Size(max = 60) String registrationNumber,
            @NotNull @DecimalMin("0.05") @DecimalMax("100.00") BigDecimal workingCapacityAcresPerHour,
            @NotNull @DecimalMin("1.00") BigDecimal pricePerUnit,
            @NotNull PricingUnit pricingUnit,
            @NotNull @DecimalMin("0.00") BigDecimal mobilizationCharge,
            @NotNull Long villageId,
            @NotEmpty List<@NotBlank String> compatibleCrops,
            @Size(max = 500) String description
    ) {}

    public record VehicleUpsertRequest(
            @NotBlank @Size(max = 50) String registrationNumber,
            @NotNull VehicleType vehicleType,
            @Size(max = 120) String brandModel,
            @NotNull @DecimalMin("50.00") @DecimalMax("100000.00") BigDecimal payloadCapacityKg,
            @NotNull @DecimalMin("1.00") BigDecimal perTripCharge,
            @NotNull Long baseVillageId
    ) {}

    public record AvailabilityWindowRequest(
            @NotNull LocalDate availableFrom,
            @NotNull LocalDate availableTo,
            @Size(max = 255) String notes
    ) {}

    public record CreateMachineryRequestDto(
            @NotNull Long farmId,
            @NotNull MachineryType machineryType,
            @NotBlank @Size(max = 80) String cropType,
            @NotNull @DecimalMin("0.01") BigDecimal acreage,
            @NotNull LocalDate preferredStartDate,
            @NotNull LocalDate preferredEndDate,
            @NotNull LocalDate deadlineDate,
            boolean sharingAllowed,
            @Size(max = 500) String notes
    ) {}

    public record CreateTransportRequestDto(
            @NotNull Long farmId,
            @NotNull Long marketId,
            @NotBlank @Size(max = 80) String produceType,
            @NotNull @DecimalMin("1.00") BigDecimal weightKg,
            @NotNull LocalDate pickupDate,
            @NotNull LocalDate deliveryDeadline,
            boolean sharingAllowed,
            @Size(max = 500) String notes
    ) {}

    public record MachineryMatchRequest(
            @NotNull Long machineryRequestId,
            @DecimalMin("1.0") @DecimalMax("30.0") BigDecimal maxDistanceKm
    ) {}

    public record CreateCooperativeMachineryProposalRequest(
            @NotNull Long machineryId,
            @NotEmpty List<Long> machineryRequestIds,
            @NotNull LocalDate scheduledStartDate
    ) {}

    public record TransportOptimizeRequest(
            @NotNull Long marketId,
            @NotNull LocalDate pickupDate,
            List<Long> requestIds
    ) {}

    public record CreateCooperativeTransportProposalRequest(
            @NotNull Long vehicleId,
            @NotNull Long marketId,
            @NotNull LocalDate pickupDate,
            @NotEmpty List<Long> requestIds
    ) {}

    public record DirectMachineryBookingRequest(
            @NotNull Long machineryId,
            @NotNull Long farmId,
            @NotNull LocalDate startDate,
            @NotNull LocalDate endDate,
            @Size(max = 500) String notes
    ) {}

    public record ApprovalActionRequest(
            @Size(max = 500) String remarks
    ) {}

    public record BookingStatusTransitionRequest(
            @NotNull BookingStatus status,
            @Size(max = 500) String reason
    ) {}

    public record CreateReviewRequest(
            @NotNull Long bookingId,
            @NotNull Long revieweeId,
            @Min(1) @Max(5) int rating,
            @Size(max = 1000) String comment
    ) {}

    public record CreateComplaintRequest(
            Long againstUserId,
            Long bookingId,
            @NotBlank @Size(max = 160) String subject,
            @NotBlank @Size(max = 1500) String description,
            @NotNull ComplaintPriority priority
    ) {}

    public record ResolveComplaintRequest(
            @NotNull ComplaintStatus status,
            @NotBlank @Size(max = 1000) String resolutionNotes
    ) {}

    public record VerificationDecisionRequest(
            @NotNull VerificationStatus status,
            @Size(max = 500) String notes
    ) {}

    public record UserStatusUpdateRequest(
            @NotNull Boolean active,
            @NotNull Boolean suspended
    ) {}
}
