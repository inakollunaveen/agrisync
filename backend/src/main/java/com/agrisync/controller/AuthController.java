package com.agrisync.controller;

import com.agrisync.dto.request.AuthRequests.ChangePasswordRequest;
import com.agrisync.dto.request.AuthRequests.LoginRequest;
import com.agrisync.dto.request.AuthRequests.RegisterRequest;
import com.agrisync.dto.response.ApiResponse;
import com.agrisync.dto.response.DomainResponses.AuthResponse;
import com.agrisync.dto.response.DomainResponses.UserProfileResponse;
import com.agrisync.security.CurrentUser;
import com.agrisync.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Account created successfully.", authService.register(req)));
    }

    @PostMapping("/login")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest req) {
        return ApiResponse.ok("Signed in successfully.", authService.login(req));
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout() {
        authService.logout(CurrentUser.id());
        return ApiResponse.ok("Signed out and token invalidated.", null);
    }

    @PostMapping("/change-password")
    public ApiResponse<AuthResponse> changePassword(@Valid @RequestBody ChangePasswordRequest req) {
        return ApiResponse.ok("Password updated. Previous sessions have been invalidated.",
                authService.changePassword(CurrentUser.id(), req));
    }

    @GetMapping("/me")
    public ApiResponse<UserProfileResponse> me() {
        return ApiResponse.ok(authService.getCurrentProfile(CurrentUser.id()));
    }
}
