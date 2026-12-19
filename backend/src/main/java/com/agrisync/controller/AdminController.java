package com.agrisync.controller;

import com.agrisync.dto.request.DomainRequests.UserStatusUpdateRequest;
import com.agrisync.dto.request.DomainRequests.VerificationDecisionRequest;
import com.agrisync.dto.response.ApiResponse;
import com.agrisync.dto.response.DomainResponses.*;
import com.agrisync.dto.response.PagedResponse;
import com.agrisync.enums.RoleName;
import com.agrisync.security.CurrentUser;
import com.agrisync.service.AdminService;
import com.agrisync.service.DashboardService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    private final AdminService adminService;
    private final DashboardService dashboardService;

    public AdminController(AdminService adminService, DashboardService dashboardService) {
        this.adminService = adminService;
        this.dashboardService = dashboardService;
    }

    @GetMapping("/users")
    public ApiResponse<PagedResponse<UserProfileResponse>> listUsers(
            @RequestParam(required = false) RoleName role,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ApiResponse.ok(adminService.listUsers(role, search, page, size));
    }

    @PostMapping("/users/{id}/status")
    public ApiResponse<UserProfileResponse> updateUserStatus(@PathVariable Long id,
                                                             @Valid @RequestBody UserStatusUpdateRequest req) {
        return ApiResponse.ok("User status updated.", adminService.updateUserStatus(id, req));
    }

    @GetMapping("/resources/pending")
    public ApiResponse<Map<String, Object>> pendingResources() {
        return ApiResponse.ok(adminService.listPendingResources());
    }

    @PostMapping("/machinery/{id}/verify")
    public ApiResponse<MachineryResponse> verifyMachinery(@PathVariable Long id,
                                                          @Valid @RequestBody VerificationDecisionRequest req) {
        return ApiResponse.ok("Machinery verification updated.",
                adminService.verifyMachinery(id, CurrentUser.id(), req));
    }

    @PostMapping("/vehicles/{id}/verify")
    public ApiResponse<VehicleResponse> verifyVehicle(@PathVariable Long id,
                                                      @Valid @RequestBody VerificationDecisionRequest req) {
        return ApiResponse.ok("Vehicle verification updated.",
                adminService.verifyVehicle(id, CurrentUser.id(), req));
    }

    @GetMapping("/analytics")
    public ApiResponse<AdminDashboardStats> analytics() {
        return ApiResponse.ok(dashboardService.adminStats());
    }
}
