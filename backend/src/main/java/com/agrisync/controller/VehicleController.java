package com.agrisync.controller;

import com.agrisync.dto.request.DomainRequests.AvailabilityWindowRequest;
import com.agrisync.dto.request.DomainRequests.VehicleUpsertRequest;
import com.agrisync.dto.response.ApiResponse;
import com.agrisync.dto.response.DomainResponses.AvailabilityWindowResponse;
import com.agrisync.dto.response.DomainResponses.VehicleResponse;
import com.agrisync.enums.RoleName;
import com.agrisync.security.CurrentUser;
import com.agrisync.service.VehicleService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/vehicles")
public class VehicleController {
    private final VehicleService vehicleService;

    public VehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    @GetMapping("/search")
    public ApiResponse<List<VehicleResponse>> search(
            @RequestParam(required = false) BigDecimal minCapacityKg,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return ApiResponse.ok(vehicleService.searchVerified(minCapacityKg, date));
    }

    @GetMapping("/mine")
    @PreAuthorize("hasAnyRole('VEHICLE_OWNER', 'ADMIN')")
    public ApiResponse<List<VehicleResponse>> mine() {
        return ApiResponse.ok(vehicleService.listMine(CurrentUser.id()));
    }

    @PostMapping
    @PreAuthorize("hasRole('VEHICLE_OWNER')")
    public ResponseEntity<ApiResponse<VehicleResponse>> create(@Valid @RequestBody VehicleUpsertRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Vehicle registered and submitted for verification.",
                        vehicleService.create(CurrentUser.id(), req)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('VEHICLE_OWNER', 'ADMIN')")
    public ApiResponse<VehicleResponse> update(@PathVariable Long id, @Valid @RequestBody VehicleUpsertRequest req) {
        boolean isAdmin = CurrentUser.require().getRole() == RoleName.ADMIN;
        return ApiResponse.ok("Vehicle updated.", vehicleService.update(id, CurrentUser.id(), isAdmin, req));
    }

    @GetMapping("/{id}/availability")
    public ApiResponse<List<AvailabilityWindowResponse>> listAvailability(@PathVariable Long id) {
        return ApiResponse.ok(vehicleService.listAvailability(id));
    }

    @PostMapping("/{id}/availability")
    @PreAuthorize("hasAnyRole('VEHICLE_OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<AvailabilityWindowResponse>> addAvailability(
            @PathVariable Long id,
            @Valid @RequestBody AvailabilityWindowRequest req
    ) {
        boolean isAdmin = CurrentUser.require().getRole() == RoleName.ADMIN;
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Availability window added.",
                        vehicleService.addAvailability(id, CurrentUser.id(), isAdmin, req)));
    }
}
