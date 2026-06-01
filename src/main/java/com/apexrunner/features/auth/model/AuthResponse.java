package com.apexrunner.features.auth.model;

import java.util.UUID;

public class AuthResponse {

    public record Register(UUID userId, String accessToken, String refreshToken) {}

    public record Login(String accessToken, String refreshToken, long expiresIn) {}

    public record TokenRefresh(String accessToken, long expiresIn) {}
}
