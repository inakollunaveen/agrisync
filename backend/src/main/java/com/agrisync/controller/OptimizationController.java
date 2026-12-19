package com.agrisync.controller;

import com.agrisync.dto.request.DomainRequests.*;
import com.agrisync.dto.response.ApiResponse;
import com.agrisync.dto.response.DomainResponses.*;
import com.agrisync.enums.RoleName;
import com.agrisync.optimization.machinery.CooperativeProposalService;
import com.agrisync.optimization.machinery.MachineryMatchingService;
import com.agrisync.optimization.transportation.TransportOptimizationService;
import com.agrisync.security.CurrentUser;
import com.agrisync.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class OptimizationController {
    private final MachineryMatchingService matchingService;
    private final CooperativeProposalService proposalService;
    private final TransportOptimizationService transportOptimizationService;
    private final BookingService bookingService;

    public OptimizationController(MachineryMatchingService matchingService,
                                  CooperativeProposalService proposalService,
                                  TransportOptimizationService transportOptimizationService,
                                  BookingService bookingService) {
        this.matchingService = matchingService;
        this.proposalService = proposalService;
        this.transportOptimizationService = transportOptimizationService;
        this.bookingService = bookingService;
    }

    @PostMapping("/optimization/machinery/match")
    @PreAuthorize("hasAnyRole('FARMER', 'ADMIN')")
    public ApiResponse<List<MachineryMatchCandidateResponse>> matchMachinery(@Valid @RequestBody MachineryMatchRequest req) {
        boolean isAdmin = CurrentUser.require().getRole() == RoleName.ADMIN;
        return ApiResponse.ok(matchingService.matchForRequest(req.machineryRequestId(), req.maxDistanceKm(), CurrentUser.id(), isAdmin));
    }

    @PostMapping("/optimization/machinery/cooperative-proposal")
    @PreAuthorize("hasAnyRole('FARMER', 'ADMIN')")
    public ResponseEntity<ApiResponse<CooperativeProposalResponse>> createMachineryProposal(
            @Valid @RequestBody CreateCooperativeMachineryProposalRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Cooperative machinery proposal created.",
                        proposalService.createMachineryProposal(req, CurrentUser.id())));
    }

    @PostMapping("/optimization/transport/plan")
    @PreAuthorize("hasAnyRole('FARMER', 'VEHICLE_OWNER', 'ADMIN')")
    public ApiResponse<List<TransportTripPlanResponse>> planTransport(@Valid @RequestBody TransportOptimizeRequest req) {
        return ApiResponse.ok(transportOptimizationService.generatePlan(req));
    }

    @PostMapping("/optimization/transport/cooperative-proposal")
    @PreAuthorize("hasAnyRole('FARMER', 'VEHICLE_OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<CooperativeProposalResponse>> createTransportProposal(
            @Valid @RequestBody CreateCooperativeTransportProposalRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Cooperative transport proposal created.",
                        transportOptimizationService.createTransportProposal(req, CurrentUser.id())));
    }

    @GetMapping("/proposals")
    public ApiResponse<List<CooperativeProposalResponse>> listProposals() {
        return ApiResponse.ok(proposalService.listForUser(CurrentUser.id()));
    }

    @GetMapping("/proposals/{id}")
    public ApiResponse<CooperativeProposalResponse> getProposal(@PathVariable Long id) {
        boolean isAdmin = CurrentUser.require().getRole() == RoleName.ADMIN;
        return ApiResponse.ok(proposalService.getById(id, CurrentUser.id(), isAdmin));
    }

    @PostMapping("/proposals/{id}/convert-to-booking")
    public ResponseEntity<ApiResponse<BookingResponse>> convertProposal(@PathVariable Long id) {
        boolean isAdmin = CurrentUser.require().getRole() == RoleName.ADMIN;
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Proposal converted to booking. Awaiting all participant approvals.",
                        bookingService.convertProposalToBooking(id, CurrentUser.id(), isAdmin)));
    }
}
