package com.agrisync.controller;

import com.agrisync.dto.request.DomainRequests.CreateMarketRequest;
import com.agrisync.dto.response.ApiResponse;
import com.agrisync.dto.response.DomainResponses.MarketResponse;
import com.agrisync.service.LocationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/markets")
public class MarketController {
    private final LocationService locationService;

    public MarketController(LocationService locationService) {
        this.locationService = locationService;
    }

    @GetMapping
    public ApiResponse<List<MarketResponse>> list(@RequestParam(defaultValue = "true") boolean activeOnly) {
        return ApiResponse.ok(locationService.listMarkets(activeOnly));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<MarketResponse>> create(@Valid @RequestBody CreateMarketRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Agricultural market added.", locationService.createMarket(req)));
    }
}
