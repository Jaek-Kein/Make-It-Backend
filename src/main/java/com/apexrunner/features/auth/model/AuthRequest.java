package com.apexrunner.features.auth.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class AuthRequest {

    public record Register(
        @Email @NotBlank String email,
        @NotBlank @Size(min = 8) String password,
        @NotBlank String name
    ) {}

    public record Login(
        @Email @NotBlank String email,
        @NotBlank String password
    ) {}

    public record RefreshToken(
        @NotBlank String refreshToken
    ) {}

    public record PasswordResetRequest(
        @Email @NotBlank String email
    ) {}

    public record PasswordResetConfirm(
        @NotBlank String token,
        @NotBlank @Size(min = 8) String newPassword
    ) {}

    public record Logout(
        @NotBlank String refreshToken
    ) {}
}
