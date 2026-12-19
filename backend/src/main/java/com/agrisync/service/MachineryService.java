package com.agrisync.service;

import com.agrisync.dto.request.DomainRequests.AvailabilityWindowRequest;
import com.agrisync.dto.request.DomainRequests.MachineryUpsertRequest;
import com.agrisync.dto.response.DomainResponses.AvailabilityWindowResponse;
import com.agrisync.dto.response.DomainResponses.MachineryResponse;
import com.agrisync.entity.*;
import com.agrisync.enums.MachineryType;
import com.agrisync.enums.VerificationStatus;
import com.agrisync.exception.BadRequestException;
import com.agrisync.exception.ForbiddenException;
import com.agrisync.exception.ResourceNotFoundException;
import com.agrisync.mapper.EntityMapper;
import com.agrisync.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class MachineryService {
    private final MachineryRepository machineryRepository;
    private final MachineryAvailabilityRepository availabilityRepository;
    private final UserRepository userRepository;
    private final VillageRepository villageRepository;
    private final EntityMapper mapper;

    public MachineryService(MachineryRepository machineryRepository,
                            MachineryAvailabilityRepository availabilityRepository,
                            UserRepository userRepository,
                            VillageRepository villageRepository,
                            EntityMapper mapper) {
        this.machineryRepository = machineryRepository;
        this.availabilityRepository = availabilityRepository;
        this.userRepository = userRepository;
        this.villageRepository = villageRepository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<MachineryResponse> searchVerified(MachineryType type, String cropType, LocalDate startDate, LocalDate endDate) {
        String normalizedCrop = (cropType != null && !cropType.isBlank()) ? cropType.trim() : null;
        return machineryRepository.searchVerified(type, normalizedCrop).stream()
                .filter(m -> {
                    if (startDate != null && endDate != null) {
                        return availabilityRepository.isAvailableForRange(m.getId(), startDate, endDate);
                    }
                    return true;
                })
                .map(mapper::toMachinery)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MachineryResponse> listMine(Long ownerId) {
        return machineryRepository.findByOwnerIdAndActiveTrueOrderByCreatedAtDesc(ownerId).stream()
                .map(mapper::toMachinery)
                .toList();
    }

    @Transactional
    public MachineryResponse create(Long ownerId, MachineryUpsertRequest req) {
        User owner = userRepository.findDetailedById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Owner account not found."));
        Village village = villageRepository.findDetailedById(req.villageId())
                .orElseThrow(() -> new ResourceNotFoundException("Village not found."));

        Machinery machine = new Machinery();
        machine.setOwner(owner);
        applyFields(machine, req, village);
        machine.setVerificationStatus(VerificationStatus.PENDING);
        machine.setActive(true);
        Machinery saved = machineryRepository.save(machine);
        return mapper.toMachinery(machineryRepository.findDetailedById(saved.getId()).orElse(saved));
    }

    @Transactional
    public MachineryResponse update(Long id, Long userId, boolean isAdmin, MachineryUpsertRequest req) {
        Machinery machine = machineryRepository.findDetailedById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Machinery not found."));
        if (!isAdmin && !machine.getOwner().getId().equals(userId)) {
            throw new ForbiddenException("You do not own this machinery.");
        }
        Village village = villageRepository.findDetailedById(req.villageId())
                .orElseThrow(() -> new ResourceNotFoundException("Village not found."));
        applyFields(machine, req, village);
        Machinery saved = machineryRepository.save(machine);
        return mapper.toMachinery(saved);
    }

    @Transactional(readOnly = true)
    public List<AvailabilityWindowResponse> listAvailability(Long machineryId) {
        return availabilityRepository.findByMachineryIdOrderByAvailableFromAsc(machineryId).stream()
                .map(a -> new AvailabilityWindowResponse(a.getId(), a.getAvailableFrom(), a.getAvailableTo(), a.isBooked(), a.getNotes()))
                .toList();
    }

    @Transactional
    public AvailabilityWindowResponse addAvailability(Long machineryId, Long userId, boolean isAdmin, AvailabilityWindowRequest req) {
        if (req.availableTo().isBefore(req.availableFrom())) {
            throw new BadRequestException("End date cannot be earlier than start date.");
        }
        Machinery machine = machineryRepository.findDetailedById(machineryId)
                .orElseThrow(() -> new ResourceNotFoundException("Machinery not found."));
        if (!isAdmin && !machine.getOwner().getId().equals(userId)) {
            throw new ForbiddenException("You do not own this machinery.");
        }
        MachineryAvailability window = new MachineryAvailability();
        window.setMachinery(machine);
        window.setAvailableFrom(req.availableFrom());
        window.setAvailableTo(req.availableTo());
        window.setBooked(false);
        window.setNotes(req.notes());
        MachineryAvailability saved = availabilityRepository.save(window);
        return new AvailabilityWindowResponse(saved.getId(), saved.getAvailableFrom(), saved.getAvailableTo(), saved.isBooked(), saved.getNotes());
    }

    private void applyFields(Machinery machine, MachineryUpsertRequest req, Village village) {
        machine.setName(req.name().trim());
        machine.setMachineryType(req.machineryType());
        machine.setBrandModel(req.brandModel());
        machine.setRegistrationNumber(req.registrationNumber() != null && !req.registrationNumber().isBlank()
                ? req.registrationNumber().trim().toUpperCase() : null);
        machine.setWorkingCapacityAcresPerHour(req.workingCapacityAcresPerHour());
        machine.setPricePerUnit(req.pricePerUnit());
        machine.setPricingUnit(req.pricingUnit());
        machine.setMobilizationCharge(req.mobilizationCharge());
        machine.setVillage(village);
        machine.setDescription(req.description());

        machine.getCompatibleCrops().clear();
        Set<String> uniqueCrops = new LinkedHashSet<>();
        for (String crop : req.compatibleCrops()) {
            if (crop != null && !crop.isBlank()) {
                uniqueCrops.add(crop.trim());
            }
        }
        for (String crop : uniqueCrops) {
            MachineryCropCompatibility cc = new MachineryCropCompatibility();
            cc.setMachinery(machine);
            cc.setCropType(crop);
            machine.getCompatibleCrops().add(cc);
        }
    }
}
