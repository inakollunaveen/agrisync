package com.agrisync.service;

import com.agrisync.dto.request.DomainRequests.AvailabilityWindowRequest;
import com.agrisync.dto.request.DomainRequests.VehicleUpsertRequest;
import com.agrisync.dto.response.DomainResponses.AvailabilityWindowResponse;
import com.agrisync.dto.response.DomainResponses.VehicleResponse;
import com.agrisync.entity.User;
import com.agrisync.entity.Vehicle;
import com.agrisync.entity.VehicleAvailability;
import com.agrisync.entity.Village;
import com.agrisync.enums.VerificationStatus;
import com.agrisync.exception.BadRequestException;
import com.agrisync.exception.ConflictException;
import com.agrisync.exception.ForbiddenException;
import com.agrisync.exception.ResourceNotFoundException;
import com.agrisync.mapper.EntityMapper;
import com.agrisync.repository.UserRepository;
import com.agrisync.repository.VehicleAvailabilityRepository;
import com.agrisync.repository.VehicleRepository;
import com.agrisync.repository.VillageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class VehicleService {
    private final VehicleRepository vehicleRepository;
    private final VehicleAvailabilityRepository availabilityRepository;
    private final UserRepository userRepository;
    private final VillageRepository villageRepository;
    private final EntityMapper mapper;

    public VehicleService(VehicleRepository vehicleRepository,
                          VehicleAvailabilityRepository availabilityRepository,
                          UserRepository userRepository,
                          VillageRepository villageRepository,
                          EntityMapper mapper) {
        this.vehicleRepository = vehicleRepository;
        this.availabilityRepository = availabilityRepository;
        this.userRepository = userRepository;
        this.villageRepository = villageRepository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<VehicleResponse> searchVerified(BigDecimal minCapacityKg, LocalDate date) {
        return vehicleRepository.searchVerified(minCapacityKg).stream()
                .filter(v -> date == null || availabilityRepository.isAvailableForRange(v.getId(), date, date))
                .map(mapper::toVehicle)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<VehicleResponse> listMine(Long ownerId) {
        return vehicleRepository.findByOwnerIdAndActiveTrueOrderByCreatedAtDesc(ownerId).stream()
                .map(mapper::toVehicle)
                .toList();
    }

    @Transactional
    public VehicleResponse create(Long ownerId, VehicleUpsertRequest req) {
        String reg = req.registrationNumber().trim().toUpperCase();
        if (vehicleRepository.existsByRegistrationNumberIgnoreCase(reg)) {
            throw new ConflictException("A vehicle with registration number " + reg + " already exists.");
        }
        User owner = userRepository.findDetailedById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Owner account not found."));
        Village village = villageRepository.findDetailedById(req.baseVillageId())
                .orElseThrow(() -> new ResourceNotFoundException("Village not found."));
        Vehicle v = new Vehicle();
        v.setOwner(owner);
        v.setRegistrationNumber(reg);
        v.setVehicleType(req.vehicleType());
        v.setBrandModel(req.brandModel());
        v.setPayloadCapacityKg(req.payloadCapacityKg());
        v.setPerTripCharge(req.perTripCharge());
        v.setBaseVillage(village);
        v.setVerificationStatus(VerificationStatus.PENDING);
        v.setActive(true);
        Vehicle saved = vehicleRepository.save(v);
        return mapper.toVehicle(vehicleRepository.findDetailedById(saved.getId()).orElse(saved));
    }

    @Transactional
    public VehicleResponse update(Long id, Long userId, boolean isAdmin, VehicleUpsertRequest req) {
        Vehicle v = vehicleRepository.findDetailedById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found."));
        if (!isAdmin && !v.getOwner().getId().equals(userId)) {
            throw new ForbiddenException("You do not own this vehicle.");
        }
        Village village = villageRepository.findDetailedById(req.baseVillageId())
                .orElseThrow(() -> new ResourceNotFoundException("Village not found."));
        v.setVehicleType(req.vehicleType());
        v.setBrandModel(req.brandModel());
        v.setPayloadCapacityKg(req.payloadCapacityKg());
        v.setPerTripCharge(req.perTripCharge());
        v.setBaseVillage(village);
        return mapper.toVehicle(vehicleRepository.save(v));
    }

    @Transactional(readOnly = true)
    public List<AvailabilityWindowResponse> listAvailability(Long vehicleId) {
        return availabilityRepository.findByVehicleIdOrderByAvailableFromAsc(vehicleId).stream()
                .map(a -> new AvailabilityWindowResponse(a.getId(), a.getAvailableFrom(), a.getAvailableTo(), a.isBooked(), a.getNotes()))
                .toList();
    }

    @Transactional
    public AvailabilityWindowResponse addAvailability(Long vehicleId, Long userId, boolean isAdmin, AvailabilityWindowRequest req) {
        if (req.availableTo().isBefore(req.availableFrom())) {
            throw new BadRequestException("End date cannot be earlier than start date.");
        }
        Vehicle v = vehicleRepository.findDetailedById(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found."));
        if (!isAdmin && !v.getOwner().getId().equals(userId)) {
            throw new ForbiddenException("You do not own this vehicle.");
        }
        VehicleAvailability window = new VehicleAvailability();
        window.setVehicle(v);
        window.setAvailableFrom(req.availableFrom());
        window.setAvailableTo(req.availableTo());
        window.setBooked(false);
        window.setNotes(req.notes());
        VehicleAvailability saved = availabilityRepository.save(window);
        return new AvailabilityWindowResponse(saved.getId(), saved.getAvailableFrom(), saved.getAvailableTo(), saved.isBooked(), saved.getNotes());
    }
}
