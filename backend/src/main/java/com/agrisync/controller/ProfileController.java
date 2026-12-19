package com.agrisync.controller;

import com.agrisync.dto.request.AuthRequests.UpdateProfileRequest;
import com.agrisync.dto.response.ApiResponse;
import com.agrisync.dto.response.DomainResponses.UserProfileResponse;
import com.agrisync.security.CurrentUser;
import com.agrisync.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/profile")
public class ProfileController {
    private final AuthService authService;

    public ProfileController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping
    public ApiResponse<UserProfileResponse> getProfile() {
        return ApiResponse.ok(authService.getCurrentProfile(CurrentUser.id()));
    }

    @PutMapping
    public ApiResponse<UserProfileResponse> updateProfile(@Valid @RequestBody UpdateProfileRequest req) {
        return ApiResponse.ok("Profile updated.", authService.updateProfile(CurrentUser.id(), req));
    }
}
