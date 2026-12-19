package com.agrisync.optimization.routing;

import com.agrisync.entity.RoutingCache;
import com.agrisync.entity.Village;
import com.agrisync.entity.VillageRoadConnectivity;
import com.agrisync.exception.BadRequestException;
import com.agrisync.repository.RoutingCacheRepository;
import com.agrisync.repository.VillageRoadConnectivityRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

@Service
public class RoutingService {
    private static final String DEFAULT_PROFILE = "driving-car";

    private final VillageRoadConnectivityRepository connectivityRepository;
    private final RoutingCacheRepository routingCacheRepository;
    private final OpenRouteServiceClient orsClient;

    public RoutingService(VillageRoadConnectivityRepository connectivityRepository,
                          RoutingCacheRepository routingCacheRepository,
                          OpenRouteServiceClient orsClient) {
        this.connectivityRepository = connectivityRepository;
        this.routingCacheRepository = routingCacheRepository;
        this.orsClient = orsClient;
    }

    public boolean areVillagesConnected(Long fromVillageId, Long toVillageId, boolean requireHeavyMachinery, BigDecimal vehicleWeightKg) {
        if (fromVillageId.equals(toVillageId)) {
            return true;
        }
        Optional<VillageRoadConnectivity> edge = connectivityRepository
                .findByFromVillageIdAndToVillageId(fromVillageId, toVillageId);
        if (edge.isEmpty() || !edge.get().isConnected()) {
            return false;
        }
        VillageRoadConnectivity c = edge.get();
        if (requireHeavyMachinery && !c.isHeavyMachineryAccessible()) {
            return false;
        }
        if (vehicleWeightKg != null && c.getMaxVehicleWeightKg() != null
                && vehicleWeightKg.compareTo(c.getMaxVehicleWeightKg()) > 0) {
            return false;
        }
        return true;
    }

    @Transactional
    public RoutingResult getRoadDistance(Village fromVillage, Village toVillage) {
        if (fromVillage.getId().equals(toVillage.getId())) {
            return new RoutingResult(BigDecimal.ZERO.setScale(3, RoundingMode.HALF_UP),
                    BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP), true, "SAME_VILLAGE");
        }
        if (!areVillagesConnected(fromVillage.getId(), toVillage.getId(), false, null)) {
            throw new BadRequestException("No verified road connectivity exists between "
                    + fromVillage.getName() + " and " + toVillage.getName() + ".");
        }

        BigDecimal oLat = scaleCoord(fromVillage.getLatitude());
        BigDecimal oLng = scaleCoord(fromVillage.getLongitude());
        BigDecimal dLat = scaleCoord(toVillage.getLatitude());
        BigDecimal dLng = scaleCoord(toVillage.getLongitude());

        Optional<RoutingCache> cached = routingCacheRepository
                .findByOriginLatAndOriginLngAndDestLatAndDestLngAndProfile(oLat, oLng, dLat, dLng, DEFAULT_PROFILE);

        if (cached.isPresent() && cached.get().getExpiresAt().isAfter(Instant.now())) {
            RoutingCache c = cached.get();
            return new RoutingResult(c.getDistanceKm(), c.getDurationMinutes(), true, c.getProvider());
        }

        RoutingResult fresh = orsClient.fetchRoadDistance(oLat, oLng, dLat, dLng, DEFAULT_PROFILE);
        RoutingCache entry = cached.orElseGet(RoutingCache::new);
        entry.setOriginLat(oLat);
        entry.setOriginLng(oLng);
        entry.setDestLat(dLat);
        entry.setDestLng(dLng);
        entry.setProfile(DEFAULT_PROFILE);
        entry.setDistanceKm(fresh.distanceKm());
        entry.setDurationMinutes(fresh.durationMinutes());
        entry.setProvider(fresh.provider());
        entry.setExpiresAt(Instant.now().plus(30, ChronoUnit.DAYS));
        routingCacheRepository.save(entry);
        return fresh;
    }

    private BigDecimal scaleCoord(BigDecimal value) {
        return value.setScale(7, RoundingMode.HALF_UP);
    }
}
