package com.agrisync.controller;

import com.agrisync.dto.response.ApiResponse;
import com.agrisync.dto.response.DomainResponses.AdminDashboardStats;
import com.agrisync.dto.response.DomainResponses.FarmerDashboardStats;
import com.agrisync.dto.response.DomainResponses.OwnerDashboardStats;
import com.agrisync.security.CurrentUser;
import com.agrisync.service.DashboardService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/dashboard")
public class DashboardController {
    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/farmer")
    @PreAuthorize("hasAnyRole('FARMER', 'ADMIN')")
    public ApiResponse<FarmerDashboardStats> farmer() {
        return ApiResponse.ok(dashboardService.farmerStats(CurrentUser.id()));
    }

    @GetMapping("/machinery-owner")
    @PreAuthorize("hasAnyRole('MACHINERY_OWNER', 'ADMIN')")
    public ApiResponse<OwnerDashboardStats> machineryOwner() {
        return ApiResponse.ok(dashboardService.machineryOwnerStats(CurrentUser.id()));
    }

    @GetMapping("/vehicle-owner")
    @PreAuthorize("hasAnyRole('VEHICLE_OWNER', 'ADMIN')")
    public ApiResponse<OwnerDashboardStats> vehicleOwner() {
        return ApiResponse.ok(dashboardService.vehicleOwnerStats(CurrentUser.id()));
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<AdminDashboardStats> admin() {
        return ApiResponse.ok(dashboardService.adminStats());
    }
}
