package com.agrisync.service;

import com.agrisync.config.AppProperties;
import com.agrisync.dto.request.DomainRequests.DirectMachineryBookingRequest;
import com.agrisync.dto.response.DomainResponses.BookingResponse;
import com.agrisync.dto.response.PagedResponse;
import com.agrisync.entity.*;
import com.agrisync.enums.*;
import com.agrisync.exception.BadRequestException;
import com.agrisync.exception.ConflictException;
import com.agrisync.exception.ForbiddenException;
import com.agrisync.exception.ResourceNotFoundException;
import com.agrisync.mapper.EntityMapper;
import com.agrisync.notification.NotificationService;
import com.agrisync.optimization.machinery.MachineryCostCalculator;
import com.agrisync.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class BookingService {
    private static final Set<BookingStatus> ACTIVE_RESERVATION_STATUSES = Set.of(
            BookingStatus.PROPOSED, BookingStatus.CONFIRMED, BookingStatus.IN_PROGRESS
    );

    private final BookingRepository bookingRepository;
    private final BookingStatusHistoryRepository historyRepository;
    private final CooperativeProposalRepository proposalRepository;
    private final MachineryRepository machineryRepository;
    private final VehicleRepository vehicleRepository;
    private final MachineryAvailabilityRepository machineryAvailabilityRepository;
    private final VehicleAvailabilityRepository vehicleAvailabilityRepository;
    private final FarmRepository farmRepository;
    private final UserRepository userRepository;
    private final MachineryRequestRepository machineryRequestRepository;
    private final TransportationRequestRepository transportationRequestRepository;
    private final MachineryCostCalculator costCalculator;
    private final NotificationService notificationService;
    private final EntityMapper mapper;
    private final AppProperties appProperties;

    public BookingService(BookingRepository bookingRepository,
                          BookingStatusHistoryRepository historyRepository,
                          CooperativeProposalRepository proposalRepository,
                          MachineryRepository machineryRepository,
                          VehicleRepository vehicleRepository,
                          MachineryAvailabilityRepository machineryAvailabilityRepository,
                          VehicleAvailabilityRepository vehicleAvailabilityRepository,
                          FarmRepository farmRepository,
                          UserRepository userRepository,
                          MachineryRequestRepository machineryRequestRepository,
                          TransportationRequestRepository transportationRequestRepository,
                          MachineryCostCalculator costCalculator,
                          NotificationService notificationService,
                          EntityMapper mapper,
                          AppProperties appProperties) {
        this.bookingRepository = bookingRepository;
        this.historyRepository = historyRepository;
        this.proposalRepository = proposalRepository;
        this.machineryRepository = machineryRepository;
        this.vehicleRepository = vehicleRepository;
        this.machineryAvailabilityRepository = machineryAvailabilityRepository;
        this.vehicleAvailabilityRepository = vehicleAvailabilityRepository;
        this.farmRepository = farmRepository;
        this.userRepository = userRepository;
        this.machineryRequestRepository = machineryRequestRepository;
        this.transportationRequestRepository = transportationRequestRepository;
        this.costCalculator = costCalculator;
        this.notificationService = notificationService;
        this.mapper = mapper;
        this.appProperties = appProperties;
    }

    @Transactional
    public BookingResponse createDirectMachineryBooking(DirectMachineryBookingRequest req, Long farmerId) {
        if (req.endDate().isBefore(req.startDate())) {
            throw new BadRequestException("End date cannot be earlier than start date.");
        }
        User farmer = userRepository.findDetailedById(farmerId)
                .orElseThrow(() -> new ResourceNotFoundException("Farmer not found."));
        Farm farm = farmRepository.findDetailedByIdAndActiveTrue(req.farmId())
                .orElseThrow(() -> new ResourceNotFoundException("Farm not found."));
        if (!farm.getFarmer().getId().equals(farmerId)) {
            throw new ForbiddenException("You can only book machinery for your own farm.");
        }

        Machinery machinery = machineryRepository.findByIdForUpdate(req.machineryId())
                .orElseThrow(() -> new ResourceNotFoundException("Machinery not found."));
        if (!machinery.isActive() || machinery.getVerificationStatus() != VerificationStatus.VERIFIED) {
            throw new BadRequestException("Only verified and active machinery can be booked.");
        }
        if (!machineryAvailabilityRepository.isAvailableForRange(machinery.getId(), req.startDate(), req.endDate())) {
            throw new ConflictException("Selected machinery is not available for the requested dates.");
        }
        if (bookingRepository.existsOverlappingMachineryBooking(machinery.getId(), ACTIVE_RESERVATION_STATUSES,
                req.startDate(), req.endDate(), null)) {
            throw new ConflictException("Selected machinery already has an overlapping booking.");
        }

        BigDecimal hours = costCalculator.calculateWorkingHours(machinery, farm.getAcreage());
        BigDecimal rental = costCalculator.calculateRentalCost(machinery, farm.getAcreage(), hours);
        BigDecimal mobilization = machinery.getMobilizationCharge().setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = rental.add(mobilization).setScale(2, RoundingMode.HALF_UP);

        Booking booking = new Booking();
        booking.setBookingCode("BK-M-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        booking.setBookingType(ProposalType.MACHINERY);
        booking.setMachinery(machinery);
        booking.setResourceOwner(machinery.getOwner());
        booking.setCreatedBy(farmer);
        booking.setStartDate(req.startDate());
        booking.setEndDate(req.endDate());
        booking.setStatus(BookingStatus.PROPOSED);
        booking.setTotalCost(total);
        booking.setEstimatedSavings(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
        booking.setNotes(req.notes());
        booking.setExpiresAt(Instant.now().plus(appProperties.getOptimization().getBookingExpiryHours(), ChronoUnit.HOURS));

        BookingCostBreakdown rentalLine = new BookingCostBreakdown();
        rentalLine.setBooking(booking);
        rentalLine.setFarmer(farmer);
        rentalLine.setFarm(farm);
        rentalLine.setLineItemType("RENTAL");
        rentalLine.setDescription(machinery.getName() + " (" + machinery.getPricingUnit() + ")");
        rentalLine.setQuantity(machinery.getPricingUnit() == PricingUnit.PER_ACRE ? farm.getAcreage() : hours);
        rentalLine.setUnitRate(machinery.getPricePerUnit());
        rentalLine.setAmount(rental);
        booking.getCostBreakdowns().add(rentalLine);

        if (mobilization.compareTo(BigDecimal.ZERO) > 0) {
            BookingCostBreakdown mobLine = new BookingCostBreakdown();
            mobLine.setBooking(booking);
            mobLine.setFarmer(farmer);
            mobLine.setFarm(farm);
            mobLine.setLineItemType("MOBILIZATION");
            mobLine.setDescription("Mobilization fee to " + farm.getVillage().getName());
            mobLine.setQuantity(BigDecimal.ONE);
            mobLine.setUnitRate(mobilization);
            mobLine.setAmount(mobilization);
            booking.getCostBreakdowns().add(mobLine);
        }

        addApproval(booking, farmer, "FARMER", ApprovalStatus.APPROVED, "Initiated direct booking");
        addApproval(booking, machinery.getOwner(), "RESOURCE_OWNER", ApprovalStatus.PENDING, null);
        addHistory(booking, null, BookingStatus.PROPOSED, farmer, "Direct machinery booking proposed");

        Booking saved = bookingRepository.save(booking);
        notificationService.send(
                machinery.getOwner(),
                "New Booking Request",
                "Farmer " + mapper.displayName(farmer) + " requested " + machinery.getName() + " (" + saved.getBookingCode() + ").",
                NotificationType.BOOKING_PROPOSED,
                "BOOKING",
                saved.getId()
        );
        return getDetailed(saved.getId(), farmerId, false);
    }

    @Transactional
    public BookingResponse convertProposalToBooking(Long proposalId, Long actorUserId, boolean isAdmin) {
        User actor = userRepository.findDetailedById(actorUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        CooperativeProposal proposal = proposalRepository.findDetailedById(proposalId)
                .orElseThrow(() -> new ResourceNotFoundException("Proposal not found."));
        if (proposal.getStatus() != BookingStatus.PROPOSED) {
            throw new ConflictException("Proposal has already been converted or closed.");
        }
        boolean involved = isAdmin
                || proposal.getCreatedBy().getId().equals(actorUserId)
                || proposal.getParticipants().stream().anyMatch(p -> p.getFarmer().getId().equals(actorUserId));
        if (!involved) {
            throw new ForbiddenException("Only proposal participants or administrators can convert this proposal.");
        }

        User owner;
        if (proposal.getProposalType() == ProposalType.MACHINERY) {
            Machinery locked = machineryRepository.findByIdForUpdate(proposal.getMachinery().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Machinery not found."));
            if (!machineryAvailabilityRepository.isAvailableForRange(locked.getId(),
                    proposal.getScheduledStartDate(), proposal.getScheduledEndDate())) {
                throw new ConflictException("Machinery is no longer available for the proposed dates.");
            }
            if (bookingRepository.existsOverlappingMachineryBooking(locked.getId(), ACTIVE_RESERVATION_STATUSES,
                    proposal.getScheduledStartDate(), proposal.getScheduledEndDate(), null)) {
                throw new ConflictException("Machinery already has an overlapping reservation.");
            }
            owner = locked.getOwner();
        } else {
            Vehicle locked = vehicleRepository.findByIdForUpdate(proposal.getVehicle().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found."));
            if (!vehicleAvailabilityRepository.isAvailableForRange(locked.getId(),
                    proposal.getScheduledStartDate(), proposal.getScheduledEndDate())) {
                throw new ConflictException("Vehicle is no longer available for the proposed pickup date.");
            }
            if (bookingRepository.existsOverlappingVehicleBooking(locked.getId(), ACTIVE_RESERVATION_STATUSES,
                    proposal.getScheduledStartDate(), proposal.getScheduledEndDate(), null)) {
                throw new ConflictException("Vehicle already has an overlapping trip reservation.");
            }
            owner = locked.getOwner();
        }

        BigDecimal serverTotal = proposal.getParticipants().stream()
                .map(CooperativeParticipant::getAllocatedCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        Booking booking = new Booking();
        booking.setBookingCode("BK-C-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        booking.setBookingType(proposal.getProposalType());
        booking.setProposal(proposal);
        booking.setMachinery(proposal.getMachinery());
        booking.setVehicle(proposal.getVehicle());
        booking.setResourceOwner(owner);
        booking.setCreatedBy(actor);
        booking.setStartDate(proposal.getScheduledStartDate());
        booking.setEndDate(proposal.getScheduledEndDate());
        booking.setStatus(BookingStatus.PROPOSED);
        booking.setTotalCost(serverTotal);
        booking.setEstimatedSavings(proposal.getEstimatedSavings());
        booking.setExpiresAt(Instant.now().plus(appProperties.getOptimization().getBookingExpiryHours(), ChronoUnit.HOURS));

        Set<Long> addedApprovers = new HashSet<>();
        for (CooperativeParticipant part : proposal.getParticipants()) {
            BookingCostBreakdown cb = new BookingCostBreakdown();
            cb.setBooking(booking);
            cb.setFarmer(part.getFarmer());
            cb.setFarm(part.getFarm());
            cb.setLineItemType(proposal.getProposalType() == ProposalType.MACHINERY ? "COOP_MACHINERY_SHARE" : "COOP_TRANSPORT_SHARE");
            cb.setDescription("Proposal " + proposal.getProposalCode() + " stop #" + part.getSequenceOrder());
            cb.setQuantity(proposal.getProposalType() == ProposalType.MACHINERY
                    ? (part.getAcreageShare() != null ? part.getAcreageShare() : BigDecimal.ONE)
                    : (part.getWeightShareKg() != null ? part.getWeightShareKg() : BigDecimal.ONE));
            cb.setUnitRate(BigDecimal.ONE);
            cb.setAmount(part.getAllocatedCost());
            booking.getCostBreakdowns().add(cb);

            if (addedApprovers.add(part.getFarmer().getId())) {
                addApproval(booking, part.getFarmer(), "FARMER", ApprovalStatus.PENDING, null);
            }
            if (part.getMachineryRequest() != null) {
                part.getMachineryRequest().setStatus(RequestStatus.BOOKED);
                machineryRequestRepository.save(part.getMachineryRequest());
            }
            if (part.getTransportationRequest() != null) {
                part.getTransportationRequest().setStatus(RequestStatus.BOOKED);
                transportationRequestRepository.save(part.getTransportationRequest());
            }
        }
        if (addedApprovers.add(owner.getId())) {
            addApproval(booking, owner, "RESOURCE_OWNER", ApprovalStatus.PENDING, null);
        }

        proposal.setStatus(BookingStatus.CONFIRMED);
        proposalRepository.save(proposal);
        addHistory(booking, null, BookingStatus.PROPOSED, actor, "Converted from cooperative proposal " + proposal.getProposalCode());

        Booking saved = bookingRepository.save(booking);
        for (BookingApproval approval : saved.getApprovals()) {
            notificationService.send(
                    approval.getUser(),
                    "Approval Required: " + saved.getBookingCode(),
                    "Please approve or reject cooperative booking " + saved.getBookingCode() + " before it expires.",
                    NotificationType.BOOKING_PROPOSED,
                    "BOOKING",
                    saved.getId()
            );
        }
        return getDetailed(saved.getId(), actorUserId, isAdmin);
    }

    @Transactional
    public BookingResponse respondApproval(Long bookingId, Long userId, boolean approve, String remarks, boolean isAdmin) {
        Booking booking = bookingRepository.findByIdForUpdate(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found."));
        if (booking.getStatus() != BookingStatus.PROPOSED) {
            throw new ConflictException("Approvals can only be recorded while booking is in PROPOSED state.");
        }
        if (booking.getExpiresAt().isBefore(Instant.now())) {
            transitionInternal(booking, BookingStatus.EXPIRED, null, "Booking expired before all approvals arrived.");
            bookingRepository.save(booking);
            throw new ConflictException("This booking has expired.");
        }
        User actor = userRepository.findDetailedById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        BookingApproval target = booking.getApprovals().stream()
                .filter(a -> a.getUser().getId().equals(userId))
                .findFirst()
                .orElseThrow(() -> new ForbiddenException("You are not a required approver for this booking."));

        if (target.getStatus() != ApprovalStatus.PENDING) {
            throw new ConflictException("You have already recorded your approval decision.");
        }
        target.setStatus(approve ? ApprovalStatus.APPROVED : ApprovalStatus.REJECTED);
        target.setRemarks(remarks);
        target.setRespondedAt(Instant.now());

        if (!approve) {
            transitionInternal(booking, BookingStatus.REJECTED, actor,
                    remarks != null && !remarks.isBlank() ? remarks : "Rejected by " + mapper.displayName(actor));
            notifyAllParticipants(booking, "Booking Rejected: " + booking.getBookingCode(),
                    "Booking " + booking.getBookingCode() + " was rejected.", NotificationType.BOOKING_REJECTED);
        } else {
            boolean allApproved = booking.getApprovals().stream()
                    .allMatch(a -> a.getStatus() == ApprovalStatus.APPROVED);
            if (allApproved) {
                transitionInternal(booking, BookingStatus.CONFIRMED, actor, "All farmers and resource owner approved.");
                notifyAllParticipants(booking, "Booking Confirmed: " + booking.getBookingCode(),
                        "All approvals received. Booking " + booking.getBookingCode() + " is now confirmed.", NotificationType.BOOKING_CONFIRMED);
            }
        }
        bookingRepository.save(booking);
        return getDetailed(booking.getId(), userId, isAdmin);
    }

    @Transactional
    public BookingResponse transitionStatus(Long bookingId, BookingStatus targetStatus, String reason, Long userId, boolean isAdmin) {
        Booking booking = bookingRepository.findByIdForUpdate(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found."));
        User actor = userRepository.findDetailedById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        boolean isOwner = booking.getResourceOwner().getId().equals(userId);
        boolean isParticipant = booking.getApprovals().stream().anyMatch(a -> a.getUser().getId().equals(userId));
        if (!isAdmin && !isOwner && !isParticipant) {
            throw new ForbiddenException("You are not authorized to modify this booking.");
        }

        BookingStatus current = booking.getStatus();
        boolean valid = isTransitionAllowed(current, targetStatus);
        if (!valid) {
            throw new ConflictException("Invalid booking transition from " + current + " to " + targetStatus + ".");
        }
        if ((targetStatus == BookingStatus.IN_PROGRESS || targetStatus == BookingStatus.COMPLETED) && !isOwner && !isAdmin) {
            throw new ForbiddenException("Only the resource owner or administrator can mark work in progress or completed.");
        }
        if (targetStatus == BookingStatus.CONFIRMED) {
            throw new BadRequestException("Bookings confirm automatically only when every required approval is recorded.");
        }

        transitionInternal(booking, targetStatus, actor, reason != null ? reason : "Updated by " + mapper.displayName(actor));
        bookingRepository.save(booking);
        notifyAllParticipants(booking,
                "Booking Updated: " + booking.getBookingCode(),
                "Status changed from " + current + " to " + targetStatus + ".",
                targetStatus == BookingStatus.CANCELLED ? NotificationType.BOOKING_CANCELLED : NotificationType.BOOKING_STATUS_CHANGED);
        return getDetailed(booking.getId(), userId, isAdmin);
    }

    private boolean isTransitionAllowed(BookingStatus from, BookingStatus to) {
        return switch (from) {
            case PROPOSED -> to == BookingStatus.CANCELLED || to == BookingStatus.REJECTED || to == BookingStatus.EXPIRED;
            case CONFIRMED -> to == BookingStatus.IN_PROGRESS || to == BookingStatus.CANCELLED;
            case IN_PROGRESS -> to == BookingStatus.COMPLETED;
            case COMPLETED, REJECTED, CANCELLED, EXPIRED -> false;
        };
    }

    @Transactional(readOnly = true)
    public PagedResponse<BookingResponse> searchBookings(Long userId, boolean isAdmin, BookingStatus status, String search, int page, int size, String sortBy, String sortDir) {
        String safeSort = Set.of("createdAt", "startDate", "totalCost", "status").contains(sortBy) ? sortBy : "createdAt";
        Sort sort = "asc".equalsIgnoreCase(sortDir) ? Sort.by(safeSort).ascending() : Sort.by(safeSort).descending();
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100), sort);
        String cleanSearch = (search != null && !search.isBlank()) ? search.trim() : null;
        Page<Booking> result = bookingRepository.searchBookings(userId, isAdmin, status, cleanSearch, pageable);
        List<BookingResponse> items = result.getContent().stream()
                .map(b -> {
                    Booking detailed = bookingRepository.findDetailedById(b.getId()).orElse(b);
                    List<BookingStatusHistory> history = historyRepository.findByBookingIdOrderByCreatedAtAsc(b.getId());
                    return mapper.toBooking(detailed, history);
                })
                .toList();
        return new PagedResponse<>(items, result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages(), result.isLast());
    }

    @Transactional(readOnly = true)
    public BookingResponse getDetailed(Long bookingId, Long userId, boolean isAdmin) {
        Booking booking = bookingRepository.findDetailedById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found."));
        boolean involved = isAdmin
                || booking.getResourceOwner().getId().equals(userId)
                || booking.getCreatedBy().getId().equals(userId)
                || booking.getApprovals().stream().anyMatch(a -> a.getUser().getId().equals(userId));
        if (!involved) {
            throw new ForbiddenException("You do not have access to this booking.");
        }
        List<BookingStatusHistory> history = historyRepository.findByBookingIdOrderByCreatedAtAsc(bookingId);
        return mapper.toBooking(booking, history);
    }

    @Transactional
    public int expireOverdueProposedBookings() {
        List<Booking> expired = bookingRepository.findByStatusAndExpiresAtBefore(BookingStatus.PROPOSED, Instant.now());
        for (Booking booking : expired) {
            transitionInternal(booking, BookingStatus.EXPIRED, null, "Automatically expired after approval deadline passed.");
            bookingRepository.save(booking);
            notifyAllParticipants(booking, "Booking Expired: " + booking.getBookingCode(),
                    "Booking " + booking.getBookingCode() + " expired because approvals were not completed in time.",
                    NotificationType.BOOKING_EXPIRED);
        }
        return expired.size();
    }

    private void addApproval(Booking booking, User user, String role, ApprovalStatus status, String remarks) {
        BookingApproval approval = new BookingApproval();
        approval.setBooking(booking);
        approval.setUser(user);
        approval.setApproverRole(role);
        approval.setStatus(status);
        approval.setRemarks(remarks);
        if (status != ApprovalStatus.PENDING) {
            approval.setRespondedAt(Instant.now());
        }
        booking.getApprovals().add(approval);
    }

    private void addHistory(Booking booking, BookingStatus from, BookingStatus to, User changedBy, String reason) {
        BookingStatusHistory history = new BookingStatusHistory();
        history.setBooking(booking);
        history.setFromStatus(from);
        history.setToStatus(to);
        history.setChangedBy(changedBy);
        history.setReason(reason);
        booking.getStatusHistory().add(history);
    }

    private void transitionInternal(Booking booking, BookingStatus to, User actor, String reason) {
        BookingStatus from = booking.getStatus();
        booking.setStatus(to);
        addHistory(booking, from, to, actor, reason);
    }

    private void notifyAllParticipants(Booking booking, String title, String message, NotificationType type) {
        Set<Long> sent = new HashSet<>();
        for (BookingApproval a : booking.getApprovals()) {
            if (sent.add(a.getUser().getId())) {
                notificationService.send(a.getUser(), title, message, type, "BOOKING", booking.getId());
            }
        }
    }
}
