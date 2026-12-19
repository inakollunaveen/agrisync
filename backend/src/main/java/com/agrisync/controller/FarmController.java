package com.agrisync.controller;

import com.agrisync.dto.request.DomainRequests.FarmRequest;
import com.agrisync.dto.response.ApiResponse;
import com.agrisync.dto.response.DomainResponses.FarmResponse;
import com.agrisync.dto.response.DomainResponses.NearbyFarmResponse;
import com.agrisync.enums.RoleName;
import com.agrisync.security.CurrentUser;
import com.agrisync.service.FarmService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/farms")
public class FarmController {
    private final FarmService farmService;

    public FarmController(FarmService farmService) {
        this.farmService = farmService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('FARMER', 'ADMIN')")
    public ApiResponse<List<FarmResponse>> listMine() {
        return ApiResponse.ok(farmService.listMyFarms(CurrentUser.id()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('FARMER', 'ADMIN')")
    public ApiResponse<FarmResponse> getById(@PathVariable Long id) {
        boolean isAdmin = CurrentUser.require().getRole() == RoleName.ADMIN;
        return ApiResponse.ok(farmService.getById(id, CurrentUser.id(), isAdmin));
    }

    @PostMapping
    @PreAuthorize("hasRole('FARMER')")
    public ResponseEntity<ApiResponse<FarmResponse>> create(@Valid @RequestBody FarmRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Farm created.", farmService.create(CurrentUser.id(), req)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('FARMER', 'ADMIN')")
    public ApiResponse<FarmResponse> update(@PathVariable Long id, @Valid @RequestBody FarmRequest req) {
        boolean isAdmin = CurrentUser.require().getRole() == RoleName.ADMIN;
        return ApiResponse.ok("Farm updated.", farmService.update(id, CurrentUser.id(), isAdmin, req));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('FARMER', 'ADMIN')")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        boolean isAdmin = CurrentUser.require().getRole() == RoleName.ADMIN;
        farmService.delete(id, CurrentUser.id(), isAdmin);
        return ApiResponse.ok("Farm removed.", null);
    }

    @GetMapping("/nearby")
    @PreAuthorize("hasAnyRole('FARMER', 'ADMIN')")
    public ApiResponse<List<NearbyFarmResponse>> nearby(@RequestParam Long farmId,
                                                        @RequestParam(required = false) BigDecimal maxDistanceKm,
                                                        @RequestParam(required = false) String cropType) {
        boolean isAdmin = CurrentUser.require().getRole() == RoleName.ADMIN;
        return ApiResponse.ok(farmService.findNearbyFarms(farmId, maxDistanceKm, cropType, CurrentUser.id(), isAdmin));
    }
}
