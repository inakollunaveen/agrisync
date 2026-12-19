package com.agrisync.optimization.machinery;

import com.agrisync.config.AppProperties;
import com.agrisync.dto.response.DomainResponses.MachineryMatchCandidateResponse;
import com.agrisync.entity.Machinery;
import com.agrisync.entity.MachineryRequest;
import com.agrisync.enums.BookingStatus;
import com.agrisync.exception.BadRequestException;
import com.agrisync.exception.ForbiddenException;
import com.agrisync.exception.ResourceNotFoundException;
import com.agrisync.mapper.EntityMapper;
import com.agrisync.optimization.routing.RoutingResult;
import com.agrisync.optimization.routing.RoutingService;
import com.agrisync.repository.BookingRepository;
import com.agrisync.repository.MachineryAvailabilityRepository;
import com.agrisync.repository.MachineryRepository;
import com.agrisync.repository.MachineryRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

@Service
public class MachineryMatchingService {
    private static final Set<BookingStatus> ACTIVE_BOOKING_STATUSES = Set.of(
            BookingStatus.PROPOSED, BookingStatus.CONFIRMED, BookingStatus.IN_PROGRESS
    );

    private final MachineryRequestRepository requestRepository;
    private final MachineryRepository machineryRepository;
    private final MachineryAvailabilityRepository availabilityRepository;
    private final BookingRepository bookingRepository;
    private final RoutingService routingService;
    private final MachineryCostCalculator costCalculator;
    private final EntityMapper mapper;
    private final AppProperties appProperties;

    public MachineryMatchingService(MachineryRequestRepository requestRepository,
                                    MachineryRepository machineryRepository,
                                    MachineryAvailabilityRepository availabilityRepository,
                                    BookingRepository bookingRepository,
                                    RoutingService routingService,
                                    MachineryCostCalculator costCalculator,
                                    EntityMapper mapper,
                                    AppProperties appProperties) {
        this.requestRepository = requestRepository;
        this.machineryRepository = machineryRepository;
        this.availabilityRepository = availabilityRepository;
        this.bookingRepository = bookingRepository;
        this.routingService = routingService;
        this.costCalculator = costCalculator;
        this.mapper = mapper;
        this.appProperties = appProperties;
    }

    @Transactional(readOnly = true)
    public List<MachineryMatchCandidateResponse> matchForRequest(Long requestId, BigDecimal requestedMaxKm, Long userId, boolean isAdmin) {
        MachineryRequest primary = requestRepository.findDetailedById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Machinery request not found."));
        if (!isAdmin && !primary.getFarmer().getId().equals(userId)) {
            throw new ForbiddenException("You can only match your own machinery requests.");
        }

        BigDecimal limit = BigDecimal.valueOf(appProperties.getOptimization().getMaxNearbyDistanceKm());
        BigDecimal maxKm = requestedMaxKm != null ? requestedMaxKm.min(limit) : limit;
        if (maxKm.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Maximum distance must be positive.");
        }

        List<Machinery> verifiedMachines = machineryRepository.searchVerified(primary.getMachineryType(), primary.getCropType());
        List<MachineryRequest> nearbyCandidates = requestRepository.findOpenMatchingRequests(
                primary.getMachineryType(),
                primary.getCropType(),
                primary.getPreferredStartDate(),
                primary.getPreferredEndDate()
        );

        List<Long> nearbyIds = new ArrayList<>();
        if (primary.isSharingAllowed()) {
            for (MachineryRequest other : nearbyCandidates) {
                if (other.getId().equals(primary.getId())) {
                    continue;
                }
                if (!routingService.areVillagesConnected(primary.getFarm().getVillage().getId(),
                        other.getFarm().getVillage().getId(), true, null)) {
                    continue;
                }
                try {
                    RoutingResult r = routingService.getRoadDistance(primary.getFarm().getVillage(), other.getFarm().getVillage());
                    if (r.distanceKm().compareTo(maxKm) <= 0) {
                        nearbyIds.add(other.getId());
                    }
                } catch (RuntimeException ignored) {
                    // Skip unroutable farms without assuming straight-line distance
                }
            }
        }

        List<MachineryMatchCandidateResponse> results = new ArrayList<>();
        for (Machinery machine : verifiedMachines) {
            if (!availabilityRepository.isAvailableForRange(machine.getId(),
                    primary.getPreferredStartDate(), primary.getPreferredEndDate())) {
                continue;
            }
            boolean overlapping = bookingRepository.existsOverlappingMachineryBooking(
                    machine.getId(), ACTIVE_BOOKING_STATUSES,
                    primary.getPreferredStartDate(), primary.getPreferredEndDate(), null);
            if (overlapping) {
                continue;
            }
            if (!routingService.areVillagesConnected(machine.getVillage().getId(),
                    primary.getFarm().getVillage().getId(), true, null)) {
                continue;
            }
            RoutingResult route = routingService.getRoadDistance(machine.getVillage(), primary.getFarm().getVillage());
            if (route.distanceKm().compareTo(maxKm) > 0) {
                continue;
            }
            BigDecimal hours = costCalculator.calculateWorkingHours(machine, primary.getAcreage());
            BigDecimal rental = costCalculator.calculateRentalCost(machine, primary.getAcreage(), hours);
            BigDecimal total = rental.add(machine.getMobilizationCharge());
            results.add(new MachineryMatchCandidateResponse(
                    machine.getId(),
                    machine.getName(),
                    machine.getMachineryType(),
                    mapper.displayName(machine.getOwner()),
                    machine.getVillage().getName(),
                    route.distanceKm(),
                    route.durationMinutes(),
                    hours,
                    rental,
                    machine.getMobilizationCharge(),
                    total,
                    nearbyIds
            ));
        }

        results.sort(Comparator.comparing(MachineryMatchCandidateResponse::totalEstimatedCost)
                .thenComparing(MachineryMatchCandidateResponse::roadDistanceKm));
        return results;
    }
}
