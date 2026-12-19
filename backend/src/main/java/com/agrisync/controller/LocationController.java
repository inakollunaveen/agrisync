package com.agrisync.controller;

import com.agrisync.dto.request.DomainRequests.CreateVillageRequest;
import com.agrisync.dto.request.DomainRequests.RouteDistanceRequest;
import com.agrisync.dto.request.DomainRequests.UpsertConnectivityRequest;
import com.agrisync.dto.response.ApiResponse;
import com.agrisync.dto.response.DomainResponses.*;
import com.agrisync.service.LocationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/locations")
public class LocationController {
    private final LocationService locationService;

    public LocationController(LocationService locationService) {
        this.locationService = locationService;
    }

    @GetMapping("/states")
    public ApiResponse<List<StateResponse>> states() {
        return ApiResponse.ok(locationService.listStates());
    }

    @GetMapping("/districts")
    public ApiResponse<List<DistrictResponse>> districts(@RequestParam Long stateId) {
        return ApiResponse.ok(locationService.listDistricts(stateId));
    }

    @GetMapping("/mandals")
    public ApiResponse<List<MandalResponse>> mandals(@RequestParam Long districtId) {
        return ApiResponse.ok(locationService.listMandals(districtId));
    }

    @GetMapping("/villages")
    public ApiResponse<List<VillageResponse>> villages(@RequestParam(required = false) Long mandalId) {
        return ApiResponse.ok(locationService.listVillages(mandalId));
    }

    @PostMapping("/villages")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<VillageResponse>> createVillage(@Valid @RequestBody CreateVillageRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Village added.", locationService.createVillage(req)));
    }

    @GetMapping("/connectivity")
    public ApiResponse<List<ConnectivityResponse>> listConnectivity() {
        return ApiResponse.ok(locationService.listConnectivity());
    }

    @PostMapping("/connectivity")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<ConnectivityResponse> upsertConnectivity(@Valid @RequestBody UpsertConnectivityRequest req) {
        return ApiResponse.ok("Road connectivity saved.", locationService.upsertConnectivity(req));
    }

    @PostMapping("/route-distance")
    public ApiResponse<RouteDistanceResponse> routeDistance(@Valid @RequestBody RouteDistanceRequest req) {
        return ApiResponse.ok(locationService.getRouteDistance(req));
    }
}
