package com.agrisync.optimization.transportation;

import com.agrisync.config.AppProperties;
import com.agrisync.dto.request.DomainRequests.CreateCooperativeTransportProposalRequest;
import com.agrisync.dto.request.DomainRequests.TransportOptimizeRequest;
import com.agrisync.dto.response.DomainResponses.*;
import com.agrisync.entity.*;
import com.agrisync.enums.*;
import com.agrisync.exception.BadRequestException;
import com.agrisync.exception.ConflictException;
import com.agrisync.exception.ForbiddenException;
import com.agrisync.exception.ResourceNotFoundException;
import com.agrisync.mapper.EntityMapper;
import com.agrisync.notification.NotificationService;
import com.agrisync.optimization.routing.RoutingService;
import com.agrisync.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class TransportOptimizationService {
    private static final Set<BookingStatus> ACTIVE_BOOKING_STATUSES = Set.of(
            BookingStatus.PROPOSED, BookingStatus.CONFIRMED, BookingStatus.IN_PROGRESS
    );

    private final TransportationRequestRepository transportRequestRepository;
    private final VehicleRepository vehicleRepository;
    private final VehicleAvailabilityRepository vehicleAvailabilityRepository;
    private final BookingRepository bookingRepository;
    private final AgriculturalMarketRepository marketRepository;
    private final CooperativeProposalRepository proposalRepository;
    private final UserRepository userRepository;
    private final FfdBinPackingService ffdBinPackingService;
    private final RoutingService routingService;
    private final NotificationService notificationService;
    private final EntityMapper mapper;
    private final AppProperties appProperties;

    public TransportOptimizationService(TransportationRequestRepository transportRequestRepository,
                                        VehicleRepository vehicleRepository,
                                        VehicleAvailabilityRepository vehicleAvailabilityRepository,
                                        BookingRepository bookingRepository,
                                        AgriculturalMarketRepository marketRepository,
                                        CooperativeProposalRepository proposalRepository,
                                        UserRepository userRepository,
                                        FfdBinPackingService ffdBinPackingService,
                                        RoutingService routingService,
                                        NotificationService notificationService,
                                        EntityMapper mapper,
                                        AppProperties appProperties) {
        this.transportRequestRepository = transportRequestRepository;
        this.vehicleRepository = vehicleRepository;
        this.vehicleAvailabilityRepository = vehicleAvailabilityRepository;
        this.bookingRepository = bookingRepository;
        this.marketRepository = marketRepository;
        this.proposalRepository = proposalRepository;
        this.userRepository = userRepository;
        this.ffdBinPackingService = ffdBinPackingService;
        this.routingService = routingService;
        this.notificationService = notificationService;
        this.mapper = mapper;
        this.appProperties = appProperties;
    }

    @Transactional(readOnly = true)
    public List<TransportTripPlanResponse> generatePlan(TransportOptimizeRequest req) {
        AgriculturalMarket market = marketRepository.findDetailedById(req.marketId())
                .orElseThrow(() -> new ResourceNotFoundException("Agricultural market not found."));

        List<TransportationRequest> requests;
        if (req.requestIds() != null && !req.requestIds().isEmpty()) {
            requests = new ArrayList<>();
            for (Long id : new LinkedHashSet<>(req.requestIds())) {
                TransportationRequest tr = transportRequestRepository.findDetailedById(id)
                        .orElseThrow(() -> new ResourceNotFoundException("Transport request #" + id + " not found."));
                if (tr.getStatus() != RequestStatus.OPEN) {
                    throw new ConflictException("Transport request #" + id + " is not open.");
                }
                if (!tr.getMarket().getId().equals(market.getId())) {
                    throw new BadRequestException("All grouped transport requests must target the same market.");
                }
                if (!tr.getPickupDate().equals(req.pickupDate())) {
                    throw new BadRequestException("All grouped transport requests must share the pickup date.");
                }
                if (!routingService.areVillagesConnected(tr.getFarm().getVillage().getId(), market.getVillage().getId(), false, tr.getWeightKg())) {
                    throw new BadRequestException("No connected road supports cargo from " + tr.getFarm().getVillage().getName()
                            + " to " + market.getName() + ".");
                }
                requests.add(tr);
            }
        } else {
            List<TransportationRequest> candidates = transportRequestRepository.findOpenForGrouping(market.getId(), req.pickupDate());
            requests = new ArrayList<>();
            for (TransportationRequest tr : candidates) {
                if (routingService.areVillagesConnected(tr.getFarm().getVillage().getId(), market.getVillage().getId(), false, tr.getWeightKg())) {
                    requests.add(tr);
                }
            }
        }

        if (requests.isEmpty()) {
            throw new BadRequestException("No connected open transport requests found for this market and pickup date.");
        }

        List<Vehicle> verified = vehicleRepository.searchVerified(null);
        List<Vehicle> available = new ArrayList<>();
        for (Vehicle v : verified) {
            if (!vehicleAvailabilityRepository.isAvailableForRange(v.getId(), req.pickupDate(), req.pickupDate())) {
                continue;
            }
            if (bookingRepository.existsOverlappingVehicleBooking(v.getId(), ACTIVE_BOOKING_STATUSES,
                    req.pickupDate(), req.pickupDate(), null)) {
                continue;
            }
            available.add(v);
        }

        List<FfdBinPackingService.PackedTrip> packed = ffdBinPackingService.pack(requests, available);
        List<TransportTripPlanResponse> response = new ArrayList<>();
        for (FfdBinPackingService.PackedTrip trip : packed) {
            List<TransportPickupAllocationResponse> pickups = trip.items().stream()
                    .map(item -> new TransportPickupAllocationResponse(
                            item.request().getId(),
                            item.request().getFarmer().getId(),
                            mapper.displayName(item.request().getFarmer()),
                            item.request().getFarm().getId(),
                            item.request().getFarm().getFarmName(),
                            item.request().getFarm().getVillage().getName(),
                            item.request().getProduceType(),
                            item.request().getWeightKg(),
                            item.pickupSequence(),
                            item.costShare(),
                            item.soloEstimatedCost(),
                            item.estimatedSavings()
                    ))
                    .toList();
            response.add(new TransportTripPlanResponse(
                    trip.vehicle().getId(),
                    trip.vehicle().getRegistrationNumber(),
                    trip.vehicle().getVehicleType().name(),
                    market.getId(),
                    market.getName(),
                    trip.capacityKg(),
                    trip.totalWeightKg(),
                    trip.remainingCapacityKg(),
                    trip.utilizationPercent(),
                    trip.tripCost(),
                    trip.soloBaselineCost(),
                    trip.totalSavings(),
                    pickups
            ));
        }
        return response;
    }

    @Transactional
    public CooperativeProposalResponse createTransportProposal(CreateCooperativeTransportProposalRequest req, Long actorUserId) {
        User actor = userRepository.findDetailedById(actorUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        Vehicle vehicle = vehicleRepository.findDetailedById(req.vehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found."));
        if (!vehicle.isActive() || vehicle.getVerificationStatus() != VerificationStatus.VERIFIED) {
            throw new BadRequestException("Only verified and active vehicles can be proposed.");
        }
        AgriculturalMarket market = marketRepository.findDetailedById(req.marketId())
                .orElseThrow(() -> new ResourceNotFoundException("Market not found."));

        if (!vehicleAvailabilityRepository.isAvailableForRange(vehicle.getId(), req.pickupDate(), req.pickupDate())) {
            throw new ConflictException("Selected vehicle is not available on " + req.pickupDate() + ".");
        }
        if (bookingRepository.existsOverlappingVehicleBooking(vehicle.getId(), ACTIVE_BOOKING_STATUSES,
                req.pickupDate(), req.pickupDate(), null)) {
            throw new ConflictException("Selected vehicle already has an active trip on " + req.pickupDate() + ".");
        }

        List<TransportationRequest> requests = new ArrayList<>();
        for (Long id : new LinkedHashSet<>(req.requestIds())) {
            TransportationRequest tr = transportRequestRepository.findDetailedById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Transport request #" + id + " not found."));
            if (tr.getStatus() != RequestStatus.OPEN) {
                throw new ConflictException("Transport request #" + id + " is no longer open.");
            }
            if (!tr.getMarket().getId().equals(market.getId()) || !tr.getPickupDate().equals(req.pickupDate())) {
                throw new BadRequestException("Grouped requests must share the same market and pickup date.");
            }
            if (!routingService.areVillagesConnected(tr.getFarm().getVillage().getId(), market.getVillage().getId(), false, tr.getWeightKg())) {
                throw new BadRequestException("No connected road supports cargo from " + tr.getFarm().getVillage().getName()
                        + " to " + market.getName() + ".");
            }
            requests.add(tr);
        }

        boolean actorInvolved = requests.stream().anyMatch(r -> r.getFarmer().getId().equals(actorUserId));
        if (!actorInvolved && actor.getRole().getName() != RoleName.ADMIN && !vehicle.getOwner().getId().equals(actorUserId)) {
            throw new ForbiddenException("You must be a participant or the vehicle owner to create this proposal.");
        }

        List<FfdBinPackingService.PackedTrip> packed = ffdBinPackingService.pack(requests, List.of(vehicle));
        FfdBinPackingService.PackedTrip trip = packed.get(0);

        CooperativeProposal proposal = new CooperativeProposal();
        proposal.setProposalCode("CP-T-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        proposal.setProposalType(ProposalType.TRANSPORT);
        proposal.setVehicle(vehicle);
        proposal.setMarket(market);
        proposal.setCreatedBy(actor);
        proposal.setScheduledStartDate(req.pickupDate());
        proposal.setScheduledEndDate(req.pickupDate());
        proposal.setTotalCargoWeightKg(trip.totalWeightKg());
        proposal.setVehicleCapacityKg(trip.capacityKg());
        proposal.setRemainingCapacityKg(trip.remainingCapacityKg());
        proposal.setUtilizationPercent(trip.utilizationPercent());
        proposal.setRentalCost(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
        proposal.setMobilizationCost(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
        proposal.setTransportCost(trip.tripCost());
        proposal.setTotalCost(trip.tripCost());
        proposal.setSoloBaselineCost(trip.soloBaselineCost());
        proposal.setEstimatedSavings(trip.totalSavings());
        proposal.setStatus(BookingStatus.PROPOSED);
        proposal.setExpiresAt(Instant.now().plus(appProperties.getOptimization().getBookingExpiryHours(), ChronoUnit.HOURS));

        for (FfdBinPackingService.PackedItem item : trip.items()) {
            TransportationRequest tr = item.request();
            CooperativeParticipant part = new CooperativeParticipant();
            part.setProposal(proposal);
            part.setFarmer(tr.getFarmer());
            part.setFarm(tr.getFarm());
            part.setTransportationRequest(tr);
            part.setSequenceOrder(item.pickupSequence());
            part.setWeightShareKg(tr.getWeightKg());
            part.setAllocatedCost(item.costShare());
            part.setSoloEstimatedCost(item.soloEstimatedCost());
            part.setEstimatedSavings(item.estimatedSavings());
            proposal.getParticipants().add(part);

            tr.setStatus(RequestStatus.MATCHED);
            transportRequestRepository.save(tr);
        }

        CooperativeProposal saved = proposalRepository.save(proposal);
        for (CooperativeParticipant part : saved.getParticipants()) {
            notificationService.send(
                    part.getFarmer(),
                    "Shared Harvest Transport Proposal",
                    "Transport proposal " + saved.getProposalCode() + " reserves vehicle "
                            + vehicle.getRegistrationNumber() + " to " + market.getName() + ".",
                    NotificationType.PROPOSAL_CREATED,
                    "PROPOSAL",
                    saved.getId()
            );
        }
        return mapper.toProposal(saved);
    }
}
