package com.agrisync.service;

import com.agrisync.dto.request.DomainRequests.*;
import com.agrisync.dto.response.DomainResponses.*;
import com.agrisync.entity.*;
import com.agrisync.exception.BadRequestException;
import com.agrisync.exception.ConflictException;
import com.agrisync.exception.ResourceNotFoundException;
import com.agrisync.mapper.EntityMapper;
import com.agrisync.optimization.routing.RoutingResult;
import com.agrisync.optimization.routing.RoutingService;
import com.agrisync.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LocationService {
    private final StateRepository stateRepository;
    private final DistrictRepository districtRepository;
    private final MandalRepository mandalRepository;
    private final VillageRepository villageRepository;
    private final VillageRoadConnectivityRepository connectivityRepository;
    private final AgriculturalMarketRepository marketRepository;
    private final RoutingService routingService;
    private final EntityMapper mapper;

    public LocationService(StateRepository stateRepository,
                           DistrictRepository districtRepository,
                           MandalRepository mandalRepository,
                           VillageRepository villageRepository,
                           VillageRoadConnectivityRepository connectivityRepository,
                           AgriculturalMarketRepository marketRepository,
                           RoutingService routingService,
                           EntityMapper mapper) {
        this.stateRepository = stateRepository;
        this.districtRepository = districtRepository;
        this.mandalRepository = mandalRepository;
        this.villageRepository = villageRepository;
        this.connectivityRepository = connectivityRepository;
        this.marketRepository = marketRepository;
        this.routingService = routingService;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<StateResponse> listStates() {
        return stateRepository.findAllByOrderByNameAsc().stream()
                .map(s -> new StateResponse(s.getId(), s.getName(), s.getCode()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<DistrictResponse> listDistricts(Long stateId) {
        return districtRepository.findByStateIdOrderByNameAsc(stateId).stream()
                .map(d -> new DistrictResponse(d.getId(), d.getState().getId(), d.getName()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MandalResponse> listMandals(Long districtId) {
        return mandalRepository.findByDistrictIdOrderByNameAsc(districtId).stream()
                .map(m -> new MandalResponse(m.getId(), m.getDistrict().getId(), m.getName()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<VillageResponse> listVillages(Long mandalId) {
        List<Village> villages = mandalId != null
                ? villageRepository.findByMandalIdOrderByNameAsc(mandalId)
                : villageRepository.findAllByOrderByNameAsc();
        return villages.stream().map(mapper::toVillage).toList();
    }

    @Transactional
    public VillageResponse createVillage(CreateVillageRequest req) {
        if (villageRepository.existsByMandalIdAndNameIgnoreCase(req.mandalId(), req.name().trim())) {
            throw new ConflictException("Village already exists in this mandal.");
        }
        Mandal mandal = mandalRepository.findById(req.mandalId())
                .orElseThrow(() -> new ResourceNotFoundException("Mandal not found."));
        Village village = new Village();
        village.setMandal(mandal);
        village.setName(req.name().trim());
        village.setLatitude(req.latitude());
        village.setLongitude(req.longitude());
        village.setRoadAccessibility(req.roadAccessibility());
        village.setPincode(req.pincode());
        Village saved = villageRepository.save(village);
        return mapper.toVillage(villageRepository.findDetailedById(saved.getId()).orElse(saved));
    }

    @Transactional(readOnly = true)
    public List<ConnectivityResponse> listConnectivity() {
        return connectivityRepository.findAllByOrderByIdAsc().stream()
                .map(mapper::toConnectivity)
                .toList();
    }

    @Transactional
    public ConnectivityResponse upsertConnectivity(UpsertConnectivityRequest req) {
        if (req.fromVillageId().equals(req.toVillageId())) {
            throw new BadRequestException("From and To villages must be different.");
        }
        Village from = villageRepository.findById(req.fromVillageId())
                .orElseThrow(() -> new ResourceNotFoundException("Source village not found."));
        Village to = villageRepository.findById(req.toVillageId())
                .orElseThrow(() -> new ResourceNotFoundException("Destination village not found."));

        VillageRoadConnectivity edge = connectivityRepository
                .findByFromVillageIdAndToVillageId(from.getId(), to.getId())
                .orElseGet(VillageRoadConnectivity::new);
        edge.setFromVillage(from);
        edge.setToVillage(to);
        edge.setConnected(req.connected());
        edge.setRoadType(req.roadType().trim());
        edge.setHeavyMachineryAccessible(req.heavyMachineryAccessible());
        edge.setMaxVehicleWeightKg(req.maxVehicleWeightKg());
        edge.setNotes(req.notes());
        VillageRoadConnectivity saved = connectivityRepository.save(edge);

        VillageRoadConnectivity reverse = connectivityRepository
                .findByFromVillageIdAndToVillageId(to.getId(), from.getId())
                .orElseGet(VillageRoadConnectivity::new);
        reverse.setFromVillage(to);
        reverse.setToVillage(from);
        reverse.setConnected(req.connected());
        reverse.setRoadType(req.roadType().trim());
        reverse.setHeavyMachineryAccessible(req.heavyMachineryAccessible());
        reverse.setMaxVehicleWeightKg(req.maxVehicleWeightKg());
        reverse.setNotes(req.notes());
        connectivityRepository.save(reverse);

        return mapper.toConnectivity(saved);
    }

    @Transactional
    public RouteDistanceResponse getRouteDistance(RouteDistanceRequest req) {
        Village from = villageRepository.findDetailedById(req.fromVillageId())
                .orElseThrow(() -> new ResourceNotFoundException("Source village not found."));
        Village to = villageRepository.findDetailedById(req.toVillageId())
                .orElseThrow(() -> new ResourceNotFoundException("Destination village not found."));
        RoutingResult r = routingService.getRoadDistance(from, to);
        return new RouteDistanceResponse(
                from.getId(), from.getName(),
                to.getId(), to.getName(),
                r.distanceKm(), r.durationMinutes(), r.cached(), r.provider()
        );
    }

    @Transactional(readOnly = true)
    public List<MarketResponse> listMarkets(boolean activeOnly) {
        List<AgriculturalMarket> markets = activeOnly
                ? marketRepository.findByActiveTrueOrderByNameAsc()
                : marketRepository.findAllByOrderByNameAsc();
        return markets.stream().map(mapper::toMarket).toList();
    }

    @Transactional
    public MarketResponse createMarket(CreateMarketRequest req) {
        Village village = villageRepository.findDetailedById(req.villageId())
                .orElseThrow(() -> new ResourceNotFoundException("Village not found."));
        AgriculturalMarket market = new AgriculturalMarket();
        market.setName(req.name().trim());
        market.setVillage(village);
        market.setMarketType(req.marketType().trim());
        market.setAddress(req.address().trim());
        market.setLatitude(req.latitude());
        market.setLongitude(req.longitude());
        market.setOperatingHours(req.operatingHours());
        market.setActive(true);
        AgriculturalMarket saved = marketRepository.save(market);
        return mapper.toMarket(marketRepository.findDetailedById(saved.getId()).orElse(saved));
    }
}
