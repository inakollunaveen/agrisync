package com.agrisync.controller;

import com.agrisync.dto.request.DomainRequests.AvailabilityWindowRequest;
import com.agrisync.dto.request.DomainRequests.MachineryUpsertRequest;
import com.agrisync.dto.response.ApiResponse;
import com.agrisync.dto.response.DomainResponses.AvailabilityWindowResponse;
import com.agrisync.dto.response.DomainResponses.MachineryResponse;
import com.agrisync.enums.MachineryType;
import com.agrisync.enums.RoleName;
import com.agrisync.security.CurrentUser;
import com.agrisync.service.MachineryService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/machinery")
public class MachineryController {
    private final MachineryService machineryService;

    public MachineryController(MachineryService machineryService) {
        this.machineryService = machineryService;
    }

    @GetMapping("/search")
    public ApiResponse<List<MachineryResponse>> search(
            @RequestParam(required = false) MachineryType type,
            @RequestParam(required = false) String cropType,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        return ApiResponse.ok(machineryService.searchVerified(type, cropType, startDate, endDate));
    }

    @GetMapping("/mine")
    @PreAuthorize("hasAnyRole('MACHINERY_OWNER', 'ADMIN')")
    public ApiResponse<List<MachineryResponse>> mine() {
        return ApiResponse.ok(machineryService.listMine(CurrentUser.id()));
    }

    @PostMapping
    @PreAuthorize("hasRole('MACHINERY_OWNER')")
    public ResponseEntity<ApiResponse<MachineryResponse>> create(@Valid @RequestBody MachineryUpsertRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Machinery listed and submitted for verification.",
                        machineryService.create(CurrentUser.id(), req)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('MACHINERY_OWNER', 'ADMIN')")
    public ApiResponse<MachineryResponse> update(@PathVariable Long id, @Valid @RequestBody MachineryUpsertRequest req) {
        boolean isAdmin = CurrentUser.require().getRole() == RoleName.ADMIN;
        return ApiResponse.ok("Machinery updated.", machineryService.update(id, CurrentUser.id(), isAdmin, req));
    }

    @GetMapping("/{id}/availability")
    public ApiResponse<List<AvailabilityWindowResponse>> listAvailability(@PathVariable Long id) {
        return ApiResponse.ok(machineryService.listAvailability(id));
    }

    @PostMapping("/{id}/availability")
    @PreAuthorize("hasAnyRole('MACHINERY_OWNER', 'ADMIN')")
    public ResponseEntity<ApiResponse<AvailabilityWindowResponse>> addAvailability(
            @PathVariable Long id,
            @Valid @RequestBody AvailabilityWindowRequest req
    ) {
        boolean isAdmin = CurrentUser.require().getRole() == RoleName.ADMIN;
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Availability window added.",
                        machineryService.addAvailability(id, CurrentUser.id(), isAdmin, req)));
    }
}
