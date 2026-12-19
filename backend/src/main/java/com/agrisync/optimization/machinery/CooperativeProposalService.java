package com.agrisync.optimization.machinery;

import com.agrisync.config.AppProperties;
import com.agrisync.dto.request.DomainRequests.CreateCooperativeMachineryProposalRequest;
import com.agrisync.dto.response.DomainResponses.CooperativeProposalResponse;
import com.agrisync.entity.*;
import com.agrisync.enums.*;
import com.agrisync.exception.BadRequestException;
import com.agrisync.exception.ConflictException;
import com.agrisync.exception.ForbiddenException;
import com.agrisync.exception.ResourceNotFoundException;
import com.agrisync.mapper.EntityMapper;
import com.agrisync.notification.NotificationService;
import com.agrisync.optimization.routing.RoutingResult;
import com.agrisync.optimization.routing.RoutingService;
import com.agrisync.optimization.scheduling.EdfSchedulerService;
import com.agrisync.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class CooperativeProposalService {
    private static final Set<BookingStatus> ACTIVE_BOOKING_STATUSES = Set.of(
            BookingStatus.PROPOSED, BookingStatus.CONFIRMED, BookingStatus.IN_PROGRESS
    );

    private final MachineryRepository machineryRepository;
    private final MachineryRequestRepository machineryRequestRepository;
    private final MachineryAvailabilityRepository machineryAvailabilityRepository;
    private final BookingRepository bookingRepository;
    private final CooperativeProposalRepository proposalRepository;
    private final UserRepository userRepository;
    private final EdfSchedulerService edfSchedulerService;
    private final MachineryCostCalculator costCalculator;
    private final RoutingService routingService;
    private final NotificationService notificationService;
    private final EntityMapper mapper;
    private final AppProperties appProperties;

    public CooperativeProposalService(MachineryRepository machineryRepository,
                                      MachineryRequestRepository machineryRequestRepository,
                                      MachineryAvailabilityRepository machineryAvailabilityRepository,
                                      BookingRepository bookingRepository,
                                      CooperativeProposalRepository proposalRepository,
                                      UserRepository userRepository,
                                      EdfSchedulerService edfSchedulerService,
                                      MachineryCostCalculator costCalculator,
                                      RoutingService routingService,
                                      NotificationService notificationService,
                                      EntityMapper mapper,
                                      AppProperties appProperties) {
        this.machineryRepository = machineryRepository;
        this.machineryRequestRepository = machineryRequestRepository;
        this.machineryAvailabilityRepository = machineryAvailabilityRepository;
        this.bookingRepository = bookingRepository;
        this.proposalRepository = proposalRepository;
        this.userRepository = userRepository;
        this.edfSchedulerService = edfSchedulerService;
        this.costCalculator = costCalculator;
        this.routingService = routingService;
        this.notificationService = notificationService;
        this.mapper = mapper;
        this.appProperties = appProperties;
    }

    @Transactional
    public CooperativeProposalResponse createMachineryProposal(CreateCooperativeMachineryProposalRequest req, Long actorUserId) {
        User actor = userRepository.findDetailedById(actorUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        Machinery machinery = machineryRepository.findDetailedById(req.machineryId())
                .orElseThrow(() -> new ResourceNotFoundException("Machinery not found."));
        if (!machinery.isActive() || machinery.getVerificationStatus() != VerificationStatus.VERIFIED) {
            throw new BadRequestException("Only verified and active machinery can be used in proposals.");
        }

        List<Long> uniqueIds = new ArrayList<>(new LinkedHashSet<>(req.machineryRequestIds()));
        List<MachineryRequest> requests = new ArrayList<>();
        for (Long id : uniqueIds) {
            MachineryRequest mr = machineryRequestRepository.findDetailedById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Machinery request #" + id + " not found."));
            if (mr.getStatus() != RequestStatus.OPEN) {
                throw new ConflictException("Machinery request #" + id + " is no longer open.");
            }
            if (uniqueIds.size() > 1 && !mr.isSharingAllowed()) {
                throw new BadRequestException("Machinery request #" + id + " does not permit cooperative sharing.");
            }
            if (mr.getMachineryType() != machinery.getMachineryType()) {
                throw new BadRequestException("Machinery type mismatch for request #" + id + ".");
            }
            boolean cropCompatible = machinery.getCompatibleCrops().stream()
                    .anyMatch(c -> c.getCropType().equalsIgnoreCase(mr.getCropType()));
            if (!cropCompatible) {
                throw new BadRequestException("Selected machinery is not compatible with crop " + mr.getCropType() + ".");
            }
            if (!routingService.areVillagesConnected(machinery.getVillage().getId(), mr.getFarm().getVillage().getId(), true, null)) {
                throw new BadRequestException("Road connectivity missing between machine village and farm " + mr.getFarm().getFarmName() + ".");
            }
            requests.add(mr);
        }

        boolean actorIncluded = requests.stream().anyMatch(r -> r.getFarmer().getId().equals(actorUserId));
        if (!actorIncluded && actor.getRole().getName() != RoleName.ADMIN) {
            throw new ForbiddenException("Proposal must include at least one of your own machinery requests.");
        }

        List<EdfSchedulerService.ScheduledSlot> slots = edfSchedulerService.schedule(machinery, requests, req.scheduledStartDate());
        EdfSchedulerService.ScheduledSlot lastSlot = slots.get(slots.size() - 1);
        LocalDate endDate = lastSlot.endAt().atZone(ZoneOffset.UTC).toLocalDate();

        if (!machineryAvailabilityRepository.isAvailableForRange(machinery.getId(), req.scheduledStartDate(), endDate)) {
            throw new ConflictException("Selected machinery is not marked available for " + req.scheduledStartDate() + " to " + endDate + ".");
        }
        if (bookingRepository.existsOverlappingMachineryBooking(machinery.getId(), ACTIVE_BOOKING_STATUSES,
                req.scheduledStartDate(), endDate, null)) {
            throw new ConflictException("Selected machinery already has an overlapping booking in that date range.");
        }

        BigDecimal totalAcreage = BigDecimal.ZERO;
        BigDecimal totalHours = BigDecimal.ZERO;
        BigDecimal totalRental = BigDecimal.ZERO;
        BigDecimal soloBaseline = BigDecimal.ZERO;
        for (EdfSchedulerService.ScheduledSlot slot : slots) {
            BigDecimal acreage = slot.request().getAcreage();
            totalAcreage = totalAcreage.add(acreage);
            totalHours = totalHours.add(slot.workingHours());
            totalRental = totalRental.add(costCalculator.calculateRentalCost(machinery, acreage, slot.workingHours()));
            soloBaseline = soloBaseline.add(costCalculator.calculateSoloTotal(machinery, acreage));
        }

        BigDecimal mobilization = machinery.getMobilizationCharge().setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalCost = totalRental.add(mobilization).setScale(2, RoundingMode.HALF_UP);
        BigDecimal savings = soloBaseline.subtract(totalCost).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);

        CooperativeProposal proposal = new CooperativeProposal();
        proposal.setProposalCode("CP-M-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        proposal.setProposalType(ProposalType.MACHINERY);
        proposal.setMachinery(machinery);
        proposal.setCreatedBy(actor);
        proposal.setScheduledStartDate(req.scheduledStartDate());
        proposal.setScheduledEndDate(endDate);
        proposal.setTotalAcreage(totalAcreage.setScale(2, RoundingMode.HALF_UP));
        proposal.setTotalWorkingHours(totalHours.setScale(2, RoundingMode.HALF_UP));
        proposal.setRentalCost(totalRental.setScale(2, RoundingMode.HALF_UP));
        proposal.setMobilizationCost(mobilization);
        proposal.setTransportCost(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
        proposal.setTotalCost(totalCost);
        proposal.setSoloBaselineCost(soloBaseline.setScale(2, RoundingMode.HALF_UP));
        proposal.setEstimatedSavings(savings);
        proposal.setStatus(BookingStatus.PROPOSED);
        proposal.setExpiresAt(Instant.now().plus(appProperties.getOptimization().getBookingExpiryHours(), ChronoUnit.HOURS));

        BigDecimal allocatedMobilizationSoFar = BigDecimal.ZERO;
        for (int i = 0; i < slots.size(); i++) {
            EdfSchedulerService.ScheduledSlot slot = slots.get(i);
            MachineryRequest mr = slot.request();
            RoutingResult route = routingService.getRoadDistance(machinery.getVillage(), mr.getFarm().getVillage());

            BigDecimal rentalShare = costCalculator.calculateRentalCost(machinery, mr.getAcreage(), slot.workingHours());
            BigDecimal mobShare;
            if (i == slots.size() - 1) {
                mobShare = mobilization.subtract(allocatedMobilizationSoFar);
            } else {
                mobShare = mobilization.multiply(mr.getAcreage()).divide(totalAcreage, 2, RoundingMode.HALF_UP);
                allocatedMobilizationSoFar = allocatedMobilizationSoFar.add(mobShare);
            }
            BigDecimal allocated = rentalShare.add(mobShare).setScale(2, RoundingMode.HALF_UP);
            BigDecimal solo = costCalculator.calculateSoloTotal(machinery, mr.getAcreage());
            BigDecimal partSavings = solo.subtract(allocated).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);

            CooperativeParticipant part = new CooperativeParticipant();
            part.setProposal(proposal);
            part.setFarmer(mr.getFarmer());
            part.setFarm(mr.getFarm());
            part.setMachineryRequest(mr);
            part.setSequenceOrder(slot.sequenceOrder());
            part.setAcreageShare(mr.getAcreage());
            part.setScheduledHours(slot.workingHours());
            part.setScheduledStartAt(slot.startAt());
            part.setScheduledEndAt(slot.endAt());
            part.setAllocatedCost(allocated);
            part.setSoloEstimatedCost(solo);
            part.setEstimatedSavings(partSavings);
            part.setDistanceKm(route.distanceKm().setScale(2, RoundingMode.HALF_UP));
            proposal.getParticipants().add(part);

            mr.setStatus(RequestStatus.MATCHED);
            machineryRequestRepository.save(mr);
        }

        CooperativeProposal saved = proposalRepository.save(proposal);
        for (CooperativeParticipant part : saved.getParticipants()) {
            notificationService.send(
                    part.getFarmer(),
                    "New Cooperative Machinery Proposal",
                    "Proposal " + saved.getProposalCode() + " includes your farm " + part.getFarm().getFarmName()
                            + ". Estimated savings: INR " + part.getEstimatedSavings() + ".",
                    NotificationType.PROPOSAL_CREATED,
                    "PROPOSAL",
                    saved.getId()
            );
        }
        return mapper.toProposal(saved);
    }

    @Transactional(readOnly = true)
    public List<CooperativeProposalResponse> listForUser(Long userId) {
        return proposalRepository.findForUser(userId).stream()
                .map(mapper::toProposal)
                .toList();
    }

    @Transactional(readOnly = true)
    public CooperativeProposalResponse getById(Long proposalId, Long userId, boolean isAdmin) {
        CooperativeProposal proposal = proposalRepository.findDetailedById(proposalId)
                .orElseThrow(() -> new ResourceNotFoundException("Proposal not found."));
        boolean involved = isAdmin
                || proposal.getCreatedBy().getId().equals(userId)
                || proposal.getParticipants().stream().anyMatch(p -> p.getFarmer().getId().equals(userId));
        if (!involved) {
            throw new ForbiddenException("You do not have access to this proposal.");
        }
        return mapper.toProposal(proposal);
    }
}
