package com.agrisync.mapper;

import com.agrisync.dto.response.DomainResponses.*;
import com.agrisync.entity.*;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class EntityMapper {

    public String displayName(User user) {
        if (user == null) {
            return "System";
        }
        UserProfile p = user.getProfile();
        return (p != null && p.getFullName() != null && !p.getFullName().isBlank())
                ? p.getFullName()
                : user.getEmail();
    }

    public UserProfileResponse toUserProfile(User user) {
        UserProfile p = user.getProfile();
        Village v = p != null ? p.getVillage() : null;
        District d = v != null ? v.getMandal().getDistrict() : null;
        State s = d != null ? d.getState() : null;
        return new UserProfileResponse(
                user.getId(),
                user.getEmail(),
                user.getRole().getName(),
                user.isActive(),
                user.isSuspended(),
                p != null ? p.getFullName() : user.getEmail(),
                p != null ? p.getPhone() : "",
                v != null ? v.getId() : null,
                v != null ? v.getName() : null,
                d != null ? d.getName() : null,
                s != null ? s.getName() : null,
                p != null ? p.getAddressLine() : null,
                p != null ? p.getOrganizationName() : null,
                p != null ? p.getPreferredLanguage() : "en",
                user.getLastLoginAt(),
                user.getCreatedAt()
        );
    }

    public VillageResponse toVillage(Village v) {
        Mandal m = v.getMandal();
        District d = m.getDistrict();
        State s = d.getState();
        return new VillageResponse(
                v.getId(),
                m.getId(), m.getName(),
                d.getId(), d.getName(),
                s.getId(), s.getName(),
                v.getName(),
                v.getLatitude(),
                v.getLongitude(),
                v.getRoadAccessibility(),
                v.getPincode()
        );
    }

    public ConnectivityResponse toConnectivity(VillageRoadConnectivity c) {
        return new ConnectivityResponse(
                c.getId(),
                c.getFromVillage().getId(),
                c.getFromVillage().getName(),
                c.getToVillage().getId(),
                c.getToVillage().getName(),
                c.isConnected(),
                c.getRoadType(),
                c.isHeavyMachineryAccessible(),
                c.getMaxVehicleWeightKg(),
                c.getNotes()
        );
    }

    public MarketResponse toMarket(AgriculturalMarket m) {
        return new MarketResponse(
                m.getId(),
                m.getName(),
                m.getVillage().getId(),
                m.getVillage().getName(),
                m.getVillage().getMandal().getDistrict().getName(),
                m.getMarketType(),
                m.getAddress(),
                m.getLatitude(),
                m.getLongitude(),
                m.getOperatingHours(),
                m.isActive()
        );
    }

    public FarmResponse toFarm(Farm f) {
        return new FarmResponse(
                f.getId(),
                f.getFarmer().getId(),
                displayName(f.getFarmer()),
                f.getFarmName(),
                f.getCropType(),
                f.getAcreage(),
                f.getVillage().getId(),
                f.getVillage().getName(),
                f.getVillage().getMandal().getName(),
                f.getVillage().getMandal().getDistrict().getName(),
                f.getRoadAccessibility(),
                f.getSurveyNumber(),
                f.getSoilType(),
                f.getIrrigationSource(),
                f.isSharingAllowed(),
                f.getNotes(),
                f.getCreatedAt()
        );
    }

    public MachineryResponse toMachinery(Machinery m) {
        List<String> crops = m.getCompatibleCrops().stream()
                .map(MachineryCropCompatibility::getCropType)
                .collect(Collectors.toList());
        return new MachineryResponse(
                m.getId(),
                m.getOwner().getId(),
                displayName(m.getOwner()),
                m.getName(),
                m.getMachineryType(),
                m.getBrandModel(),
                m.getRegistrationNumber(),
                m.getWorkingCapacityAcresPerHour(),
                m.getPricePerUnit(),
                m.getPricingUnit(),
                m.getMobilizationCharge(),
                m.getVillage().getId(),
                m.getVillage().getName(),
                m.getVillage().getMandal().getDistrict().getName(),
                crops,
                m.getDescription(),
                m.getVerificationStatus(),
                m.getVerificationNotes(),
                m.isActive(),
                m.getCreatedAt()
        );
    }

    public VehicleResponse toVehicle(Vehicle v) {
        return new VehicleResponse(
                v.getId(),
                v.getOwner().getId(),
                displayName(v.getOwner()),
                v.getRegistrationNumber(),
                v.getVehicleType(),
                v.getBrandModel(),
                v.getPayloadCapacityKg(),
                v.getPerTripCharge(),
                v.getBaseVillage().getId(),
                v.getBaseVillage().getName(),
                v.getBaseVillage().getMandal().getDistrict().getName(),
                v.getVerificationStatus(),
                v.getVerificationNotes(),
                v.isActive(),
                v.getCreatedAt()
        );
    }

    public MachineryRequestResponse toMachineryRequest(MachineryRequest r) {
        return new MachineryRequestResponse(
                r.getId(),
                r.getFarmer().getId(),
                displayName(r.getFarmer()),
                r.getFarm().getId(),
                r.getFarm().getFarmName(),
                r.getFarm().getVillage().getName(),
                r.getMachineryType(),
                r.getCropType(),
                r.getAcreage(),
                r.getPreferredStartDate(),
                r.getPreferredEndDate(),
                r.getDeadlineDate(),
                r.isSharingAllowed(),
                r.getStatus(),
                r.getNotes(),
                r.getCreatedAt()
        );
    }

    public TransportRequestResponse toTransportRequest(TransportationRequest t) {
        return new TransportRequestResponse(
                t.getId(),
                t.getFarmer().getId(),
                displayName(t.getFarmer()),
                t.getFarm().getId(),
                t.getFarm().getFarmName(),
                t.getFarm().getVillage().getName(),
                t.getMarket().getId(),
                t.getMarket().getName(),
                t.getProduceType(),
                t.getWeightKg(),
                t.getPickupDate(),
                t.getDeliveryDeadline(),
                t.isSharingAllowed(),
                t.getStatus(),
                t.getNotes(),
                t.getCreatedAt()
        );
    }

    public CooperativeProposalResponse toProposal(CooperativeProposal p) {
        List<CooperativeParticipantResponse> participants = p.getParticipants().stream()
                .map(part -> new CooperativeParticipantResponse(
                        part.getId(),
                        part.getFarmer().getId(),
                        displayName(part.getFarmer()),
                        part.getFarm().getId(),
                        part.getFarm().getFarmName(),
                        part.getFarm().getVillage().getName(),
                        part.getSequenceOrder(),
                        part.getAcreageShare(),
                        part.getWeightShareKg(),
                        part.getScheduledHours(),
                        part.getScheduledStartAt(),
                        part.getScheduledEndAt(),
                        part.getAllocatedCost(),
                        part.getSoloEstimatedCost(),
                        part.getEstimatedSavings(),
                        part.getDistanceKm()
                ))
                .collect(Collectors.toList());
        return new CooperativeProposalResponse(
                p.getId(),
                p.getProposalCode(),
                p.getProposalType(),
                p.getMachinery() != null ? p.getMachinery().getId() : null,
                p.getMachinery() != null ? p.getMachinery().getName() : null,
                p.getVehicle() != null ? p.getVehicle().getId() : null,
                p.getVehicle() != null ? p.getVehicle().getRegistrationNumber() : null,
                p.getMarket() != null ? p.getMarket().getId() : null,
                p.getMarket() != null ? p.getMarket().getName() : null,
                p.getScheduledStartDate(),
                p.getScheduledEndDate(),
                p.getTotalAcreage(),
                p.getTotalWorkingHours(),
                p.getTotalCargoWeightKg(),
                p.getVehicleCapacityKg(),
                p.getRemainingCapacityKg(),
                p.getUtilizationPercent(),
                p.getRentalCost(),
                p.getMobilizationCost(),
                p.getTransportCost(),
                p.getTotalCost(),
                p.getSoloBaselineCost(),
                p.getEstimatedSavings(),
                p.getStatus(),
                p.getExpiresAt(),
                participants,
                p.getCreatedAt()
        );
    }

    public BookingResponse toBooking(Booking b, List<BookingStatusHistory> history) {
        List<BookingApprovalResponse> approvals = b.getApprovals().stream()
                .map(a -> new BookingApprovalResponse(
                        a.getId(),
                        a.getUser().getId(),
                        displayName(a.getUser()),
                        a.getApproverRole(),
                        a.getStatus(),
                        a.getRemarks(),
                        a.getRespondedAt()
                ))
                .collect(Collectors.toList());
        List<BookingCostBreakdownResponse> breakdowns = b.getCostBreakdowns().stream()
                .map(cb -> new BookingCostBreakdownResponse(
                        cb.getId(),
                        cb.getFarmer().getId(),
                        displayName(cb.getFarmer()),
                        cb.getFarm().getId(),
                        cb.getFarm().getFarmName(),
                        cb.getLineItemType(),
                        cb.getDescription(),
                        cb.getQuantity(),
                        cb.getUnitRate(),
                        cb.getAmount()
                ))
                .collect(Collectors.toList());
        List<BookingStatusHistoryResponse> historyResponses = history.stream()
                .map(h -> new BookingStatusHistoryResponse(
                        h.getId(),
                        h.getFromStatus(),
                        h.getToStatus(),
                        displayName(h.getChangedBy()),
                        h.getReason(),
                        h.getCreatedAt()
                ))
                .collect(Collectors.toList());
        return new BookingResponse(
                b.getId(),
                b.getBookingCode(),
                b.getBookingType(),
                b.getProposal() != null ? b.getProposal().getId() : null,
                b.getMachinery() != null ? b.getMachinery().getId() : null,
                b.getMachinery() != null ? b.getMachinery().getName() : null,
                b.getVehicle() != null ? b.getVehicle().getId() : null,
                b.getVehicle() != null ? b.getVehicle().getRegistrationNumber() : null,
                b.getResourceOwner().getId(),
                displayName(b.getResourceOwner()),
                b.getStartDate(),
                b.getEndDate(),
                b.getStatus(),
                b.getTotalCost(),
                b.getEstimatedSavings(),
                b.getNotes(),
                b.getExpiresAt(),
                approvals,
                breakdowns,
                historyResponses,
                b.getCreatedAt()
        );
    }

    public NotificationResponse toNotification(Notification n) {
        return new NotificationResponse(
                n.getId(),
                n.getTitle(),
                n.getMessage(),
                n.getNotificationType(),
                n.getReferenceType(),
                n.getReferenceId(),
                n.isRead(),
                n.getReadAt(),
                n.getCreatedAt()
        );
    }

    public ReviewResponse toReview(Review r) {
        return new ReviewResponse(
                r.getId(),
                r.getBooking().getId(),
                r.getBooking().getBookingCode(),
                r.getReviewer().getId(),
                displayName(r.getReviewer()),
                r.getReviewee().getId(),
                r.getMachinery() != null ? r.getMachinery().getId() : null,
                r.getVehicle() != null ? r.getVehicle().getId() : null,
                r.getRating(),
                r.getComment(),
                r.getCreatedAt()
        );
    }

    public ComplaintResponse toComplaint(Complaint c) {
        return new ComplaintResponse(
                c.getId(),
                c.getRaisedBy().getId(),
                displayName(c.getRaisedBy()),
                c.getAgainstUser() != null ? c.getAgainstUser().getId() : null,
                c.getAgainstUser() != null ? displayName(c.getAgainstUser()) : null,
                c.getBooking() != null ? c.getBooking().getId() : null,
                c.getBooking() != null ? c.getBooking().getBookingCode() : null,
                c.getSubject(),
                c.getDescription(),
                c.getPriority(),
                c.getStatus(),
                c.getAdminResolutionNotes(),
                c.getResolvedBy() != null ? displayName(c.getResolvedBy()) : null,
                c.getResolvedAt(),
                c.getCreatedAt()
        );
    }
}
