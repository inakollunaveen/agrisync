package com.agrisync.controller;

import com.agrisync.dto.request.DomainRequests.CreateMachineryRequestDto;
import com.agrisync.dto.request.DomainRequests.CreateTransportRequestDto;
import com.agrisync.dto.response.ApiResponse;
import com.agrisync.dto.response.DomainResponses.MachineryRequestResponse;
import com.agrisync.dto.response.DomainResponses.TransportRequestResponse;
import com.agrisync.enums.RoleName;
import com.agrisync.security.CurrentUser;
import com.agrisync.service.RequestService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/requests")
public class RequestController {
    private final RequestService requestService;

    public RequestController(RequestService requestService) {
        this.requestService = requestService;
    }

    @GetMapping("/machinery/mine")
    @PreAuthorize("hasAnyRole('FARMER', 'ADMIN')")
    public ApiResponse<List<MachineryRequestResponse>> myMachineryRequests() {
        return ApiResponse.ok(requestService.listMyMachineryRequests(CurrentUser.id()));
    }

    @PostMapping("/machinery")
    @PreAuthorize("hasRole('FARMER')")
    public ResponseEntity<ApiResponse<MachineryRequestResponse>> createMachineryRequest(
            @Valid @RequestBody CreateMachineryRequestDto req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Machinery request posted.",
                        requestService.createMachineryRequest(CurrentUser.id(), req)));
    }

    @PostMapping("/machinery/{id}/cancel")
    @PreAuthorize("hasAnyRole('FARMER', 'ADMIN')")
    public ApiResponse<MachineryRequestResponse> cancelMachineryRequest(@PathVariable Long id) {
        boolean isAdmin = CurrentUser.require().getRole() == RoleName.ADMIN;
        return ApiResponse.ok("Request cancelled.",
                requestService.cancelMachineryRequest(id, CurrentUser.id(), isAdmin));
    }

    @GetMapping("/transport/mine")
    @PreAuthorize("hasAnyRole('FARMER', 'ADMIN')")
    public ApiResponse<List<TransportRequestResponse>> myTransportRequests() {
        return ApiResponse.ok(requestService.listMyTransportRequests(CurrentUser.id()));
    }

    @GetMapping("/transport/open")
    @PreAuthorize("hasAnyRole('VEHICLE_OWNER', 'FARMER', 'ADMIN')")
    public ApiResponse<List<TransportRequestResponse>> openTransportRequests() {
        return ApiResponse.ok(requestService.listOpenTransportRequests());
    }

    @PostMapping("/transport")
    @PreAuthorize("hasRole('FARMER')")
    public ResponseEntity<ApiResponse<TransportRequestResponse>> createTransportRequest(
            @Valid @RequestBody CreateTransportRequestDto req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Transportation request posted.",
                        requestService.createTransportRequest(CurrentUser.id(), req)));
    }

    @PostMapping("/transport/{id}/cancel")
    @PreAuthorize("hasAnyRole('FARMER', 'ADMIN')")
    public ApiResponse<TransportRequestResponse> cancelTransportRequest(@PathVariable Long id) {
        boolean isAdmin = CurrentUser.require().getRole() == RoleName.ADMIN;
        return ApiResponse.ok("Request cancelled.",
                requestService.cancelTransportRequest(id, CurrentUser.id(), isAdmin));
    }
}
