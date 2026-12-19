package com.agrisync.dto.request;

import com.agrisync.enums.RoleName;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public final class AuthRequests {
    private AuthRequests() {}

    public record RegisterRequest(
            @NotBlank @Email @Size(max = 160) String email,
            @NotBlank @Size(min = 8, max = 100) String password,
            @NotNull RoleName role,
            @NotBlank @Size(max = 120) String fullName,
            @NotBlank @Pattern(regexp = "^[0-9+\\-\\s]{8,20}$", message = "Enter a valid phone number.") String phone,
            Long villageId,
            @Size(max = 255) String addressLine,
            @Size(max = 140) String organizationName
    ) {}

    public record LoginRequest(
            @NotBlank @Email String email,
            @NotBlank String password
    ) {}

    public record ChangePasswordRequest(
            @NotBlank String currentPassword,
            @NotBlank @Size(min = 8, max = 100) String newPassword
    ) {}

    public record UpdateProfileRequest(
            @NotBlank @Size(max = 120) String fullName,
            @NotBlank @Pattern(regexp = "^[0-9+\\-\\s]{8,20}$", message = "Enter a valid phone number.") String phone,
            Long villageId,
            @Size(max = 255) String addressLine,
            @Size(max = 140) String organizationName,
            @Size(max = 20) String preferredLanguage
    ) {}
}
