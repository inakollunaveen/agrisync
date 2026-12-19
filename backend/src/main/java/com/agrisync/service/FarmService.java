package com.agrisync.service;

import com.agrisync.config.AppProperties;
import com.agrisync.dto.request.DomainRequests.FarmRequest;
import com.agrisync.dto.response.DomainResponses.FarmResponse;
import com.agrisync.dto.response.DomainResponses.NearbyFarmResponse;
import com.agrisync.entity.Farm;
import com.agrisync.entity.User;
import com.agrisync.entity.Village;
import com.agrisync.enums.BookingStatus;
import com.agrisync.exception.ConflictException;
import com.agrisync.exception.ForbiddenException;
import com.agrisync.exception.ResourceNotFoundException;
import com.agrisync.mapper.EntityMapper;
import com.agrisync.optimization.routing.RoutingResult;
import com.agrisync.optimization.routing.RoutingService;
import com.agrisync.repository.BookingRepository;
import com.agrisync.repository.FarmRepository;
import com.agrisync.repository.UserRepository;
import com.agrisync.repository.VillageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

@Service
public class FarmService {
    private static final Set<BookingStatus> ACTIVE_STATUSES = Set.of(
            BookingStatus.PROPOSED, BookingStatus.CONFIRMED, BookingStatus.IN_PROGRESS
    );

    private final FarmRepository farmRepository;
    private final UserRepository userRepository;
    private final VillageRepository villageRepository;
    private final BookingRepository bookingRepository;
    private final RoutingService routingService;
    private final AppProperties appProperties;
    private final EntityMapper mapper;

    public FarmService(FarmRepository farmRepository,
                       UserRepository userRepository,
                       VillageRepository villageRepository,
                       BookingRepository bookingRepository,
                       RoutingService routingService,
                       AppProperties appProperties,
                       EntityMapper mapper) {
        this.farmRepository = farmRepository;
        this.userRepository = userRepository;
        this.villageRepository = villageRepository;
        this.bookingRepository = bookingRepository;
        this.routingService = routingService;
        this.appProperties = appProperties;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<FarmResponse> listMyFarms(Long farmerId) {
        return farmRepository.findByFarmerIdAndActiveTrueOrderByCreatedAtDesc(farmerId).stream()
                .map(mapper::toFarm)
                .toList();
    }

    @Transactional(readOnly = true)
    public FarmResponse getById(Long farmId, Long userId, boolean isAdmin) {
        Farm farm = farmRepository.findDetailedByIdAndActiveTrue(farmId)
                .orElseThrow(() -> new ResourceNotFoundException("Farm not found."));
        if (!isAdmin && !farm.getFarmer().getId().equals(userId)) {
            throw new ForbiddenException("You do not own this farm.");
        }
        return mapper.toFarm(farm);
    }

    @Transactional
    public FarmResponse create(Long farmerId, FarmRequest req) {
        User farmer = userRepository.findDetailedById(farmerId)
                .orElseThrow(() -> new ResourceNotFoundException("Farmer not found."));
        Village village = villageRepository.findDetailedById(req.villageId())
                .orElseThrow(() -> new ResourceNotFoundException("Selected village not found."));
        Farm farm = new Farm();
        farm.setFarmer(farmer);
        applyFields(farm, req, village);
        farm.setActive(true);
        Farm saved = farmRepository.save(farm);
        return mapper.toFarm(farmRepository.findDetailedByIdAndActiveTrue(saved.getId()).orElse(saved));
    }

    @Transactional
    public FarmResponse update(Long farmId, Long userId, boolean isAdmin, FarmRequest req) {
        Farm farm = farmRepository.findDetailedByIdAndActiveTrue(farmId)
                .orElseThrow(() -> new ResourceNotFoundException("Farm not found."));
        if (!isAdmin && !farm.getFarmer().getId().equals(userId)) {
            throw new ForbiddenException("You do not own this farm.");
        }
        Village village = villageRepository.findDetailedById(req.villageId())
                .orElseThrow(() -> new ResourceNotFoundException("Selected village not found."));
        applyFields(farm, req, village);
        Farm saved = farmRepository.save(farm);
        return mapper.toFarm(saved);
    }

    @Transactional
    public void delete(Long farmId, Long userId, boolean isAdmin) {
        Farm farm = farmRepository.findDetailedByIdAndActiveTrue(farmId)
                .orElseThrow(() -> new ResourceNotFoundException("Farm not found."));
        if (!isAdmin && !farm.getFarmer().getId().equals(userId)) {
            throw new ForbiddenException("You do not own this farm.");
        }
        if (bookingRepository.existsActiveBookingForFarm(farmId, ACTIVE_STATUSES)) {
            throw new ConflictException("This farm cannot be deleted while tied to active bookings.");
        }
        farm.setActive(false);
        farmRepository.save(farm);
    }

    @Transactional(readOnly = true)
    public List<NearbyFarmResponse> findNearbyFarms(Long farmId, BigDecimal requestedRadiusKm, String cropType, Long userId, boolean isAdmin) {
        Farm origin = farmRepository.findDetailedByIdAndActiveTrue(farmId)
                .orElseThrow(() -> new ResourceNotFoundException("Reference farm not found."));
        if (!isAdmin && !origin.getFarmer().getId().equals(userId)) {
            throw new ForbiddenException("You can only search neighbors from your own farm.");
        }
        BigDecimal maxAllowed = BigDecimal.valueOf(appProperties.getOptimization().getMaxNearbyDistanceKm());
        BigDecimal radiusKm = (requestedRadiusKm != null && requestedRadiusKm.compareTo(BigDecimal.ZERO) > 0)
                ? requestedRadiusKm.min(maxAllowed)
                : maxAllowed;

        String cropFilter = (cropType != null && !cropType.isBlank()) ? cropType.trim() : null;
        List<Farm> candidates = farmRepository.findNearbyCandidateFarms(origin.getFarmer().getId(), cropFilter);
        List<NearbyFarmResponse> results = new ArrayList<>();

        for (Farm candidate : candidates) {
            if (!routingService.areVillagesConnected(origin.getVillage().getId(), candidate.getVillage().getId(), false, null)) {
                continue;
            }
            try {
                RoutingResult route = routingService.getRoadDistance(origin.getVillage(), candidate.getVillage());
                if (route.distanceKm().compareTo(radiusKm) <= 0) {
                    results.add(new NearbyFarmResponse(
                            candidate.getId(),
                            candidate.getFarmer().getId(),
                            mapper.displayName(candidate.getFarmer()),
                            candidate.getFarmName(),
                            candidate.getCropType(),
                            candidate.getAcreage(),
                            candidate.getVillage().getName(),
                            route.distanceKm(),
                            route.durationMinutes(),
                            candidate.getRoadAccessibility()
                    ));
                }
            } catch (RuntimeException ignored) {
                // Skip unroutable farms rather than falling back to straight-line distance
            }
        }

        results.sort(Comparator.comparing(NearbyFarmResponse::roadDistanceKm));
        return results;
    }

    private void applyFields(Farm farm, FarmRequest req, Village village) {
        farm.setFarmName(req.farmName().trim());
        farm.setCropType(req.cropType().trim());
        farm.setAcreage(req.acreage());
        farm.setVillage(village);
        farm.setRoadAccessibility(req.roadAccessibility());
        farm.setSurveyNumber(req.surveyNumber());
        farm.setSoilType(req.soilType());
        farm.setIrrigationSource(req.irrigationSource());
        farm.setSharingAllowed(req.sharingAllowed());
        farm.setNotes(req.notes());
    }
}
