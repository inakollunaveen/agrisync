package com.agrisync.service;

import com.agrisync.dto.request.DomainRequests.CreateMachineryRequestDto;
import com.agrisync.dto.request.DomainRequests.CreateTransportRequestDto;
import com.agrisync.dto.response.DomainResponses.MachineryRequestResponse;
import com.agrisync.dto.response.DomainResponses.TransportRequestResponse;
import com.agrisync.entity.AgriculturalMarket;
import com.agrisync.entity.Farm;
import com.agrisync.entity.MachineryRequest;
import com.agrisync.entity.TransportationRequest;
import com.agrisync.enums.RequestStatus;
import com.agrisync.exception.BadRequestException;
import com.agrisync.exception.ConflictException;
import com.agrisync.exception.ForbiddenException;
import com.agrisync.exception.ResourceNotFoundException;
import com.agrisync.mapper.EntityMapper;
import com.agrisync.repository.AgriculturalMarketRepository;
import com.agrisync.repository.FarmRepository;
import com.agrisync.repository.MachineryRequestRepository;
import com.agrisync.repository.TransportationRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RequestService {
    private final MachineryRequestRepository machineryRequestRepository;
    private final TransportationRequestRepository transportationRequestRepository;
    private final FarmRepository farmRepository;
    private final AgriculturalMarketRepository marketRepository;
    private final EntityMapper mapper;

    public RequestService(MachineryRequestRepository machineryRequestRepository,
                          TransportationRequestRepository transportationRequestRepository,
                          FarmRepository farmRepository,
                          AgriculturalMarketRepository marketRepository,
                          EntityMapper mapper) {
        this.machineryRequestRepository = machineryRequestRepository;
        this.transportationRequestRepository = transportationRequestRepository;
        this.farmRepository = farmRepository;
        this.marketRepository = marketRepository;
        this.mapper = mapper;
    }

    @Transactional
    public MachineryRequestResponse createMachineryRequest(Long farmerId, CreateMachineryRequestDto req) {
        if (req.preferredEndDate().isBefore(req.preferredStartDate())) {
            throw new BadRequestException("Preferred end date cannot precede start date.");
        }
        if (req.deadlineDate().isBefore(req.preferredStartDate())) {
            throw new BadRequestException("Deadline date cannot precede start date.");
        }
        Farm farm = farmRepository.findDetailedByIdAndActiveTrue(req.farmId())
                .orElseThrow(() -> new ResourceNotFoundException("Farm not found."));
        if (!farm.getFarmer().getId().equals(farmerId)) {
            throw new ForbiddenException("You can only create requests for your own farm.");
        }
        MachineryRequest mr = new MachineryRequest();
        mr.setFarmer(farm.getFarmer());
        mr.setFarm(farm);
        mr.setMachineryType(req.machineryType());
        mr.setCropType(req.cropType().trim());
        mr.setAcreage(req.acreage());
        mr.setPreferredStartDate(req.preferredStartDate());
        mr.setPreferredEndDate(req.preferredEndDate());
        mr.setDeadlineDate(req.deadlineDate());
        mr.setSharingAllowed(req.sharingAllowed());
        mr.setStatus(RequestStatus.OPEN);
        mr.setNotes(req.notes());
        MachineryRequest saved = machineryRequestRepository.save(mr);
        return mapper.toMachineryRequest(machineryRequestRepository.findDetailedById(saved.getId()).orElse(saved));
    }

    @Transactional(readOnly = true)
    public List<MachineryRequestResponse> listMyMachineryRequests(Long farmerId) {
        return machineryRequestRepository.findByFarmerIdOrderByCreatedAtDesc(farmerId).stream()
                .map(mapper::toMachineryRequest)
                .toList();
    }

    @Transactional
    public MachineryRequestResponse cancelMachineryRequest(Long id, Long farmerId, boolean isAdmin) {
        MachineryRequest mr = machineryRequestRepository.findDetailedById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Machinery request not found."));
        if (!isAdmin && !mr.getFarmer().getId().equals(farmerId)) {
            throw new ForbiddenException("You do not own this request.");
        }
        if (mr.getStatus() == RequestStatus.BOOKED) {
            throw new ConflictException("Booked requests cannot be cancelled directly.");
        }
        mr.setStatus(RequestStatus.CANCELLED);
        return mapper.toMachineryRequest(machineryRequestRepository.save(mr));
    }

    @Transactional
    public TransportRequestResponse createTransportRequest(Long farmerId, CreateTransportRequestDto req) {
        if (req.deliveryDeadline().isBefore(req.pickupDate())) {
            throw new BadRequestException("Delivery deadline cannot precede pickup date.");
        }
        Farm farm = farmRepository.findDetailedByIdAndActiveTrue(req.farmId())
                .orElseThrow(() -> new ResourceNotFoundException("Farm not found."));
        if (!farm.getFarmer().getId().equals(farmerId)) {
            throw new ForbiddenException("You can only create transport requests for your own farm.");
        }
        AgriculturalMarket market = marketRepository.findDetailedById(req.marketId())
                .orElseThrow(() -> new ResourceNotFoundException("Market not found."));
        TransportationRequest tr = new TransportationRequest();
        tr.setFarmer(farm.getFarmer());
        tr.setFarm(farm);
        tr.setMarket(market);
        tr.setProduceType(req.produceType().trim());
        tr.setWeightKg(req.weightKg());
        tr.setPickupDate(req.pickupDate());
        tr.setDeliveryDeadline(req.deliveryDeadline());
        tr.setSharingAllowed(req.sharingAllowed());
        tr.setStatus(RequestStatus.OPEN);
        tr.setNotes(req.notes());
        TransportationRequest saved = transportationRequestRepository.save(tr);
        return mapper.toTransportRequest(transportationRequestRepository.findDetailedById(saved.getId()).orElse(saved));
    }

    @Transactional(readOnly = true)
    public List<TransportRequestResponse> listMyTransportRequests(Long farmerId) {
        return transportationRequestRepository.findByFarmerIdOrderByCreatedAtDesc(farmerId).stream()
                .map(mapper::toTransportRequest)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TransportRequestResponse> listOpenTransportRequests() {
        return transportationRequestRepository.findByStatusOrderByPickupDateAsc(RequestStatus.OPEN).stream()
                .map(mapper::toTransportRequest)
                .toList();
    }

    @Transactional
    public TransportRequestResponse cancelTransportRequest(Long id, Long farmerId, boolean isAdmin) {
        TransportationRequest tr = transportationRequestRepository.findDetailedById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transport request not found."));
        if (!isAdmin && !tr.getFarmer().getId().equals(farmerId)) {
            throw new ForbiddenException("You do not own this request.");
        }
        if (tr.getStatus() == RequestStatus.BOOKED) {
            throw new ConflictException("Booked requests cannot be cancelled directly.");
        }
        tr.setStatus(RequestStatus.CANCELLED);
        return mapper.toTransportRequest(transportationRequestRepository.save(tr));
    }
}
