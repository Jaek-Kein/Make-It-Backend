package com.apexrunner.features.auth.api;

import com.apexrunner.entities.PasswordResetToken;
import com.apexrunner.entities.RefreshToken;
import com.apexrunner.entities.User;
import com.apexrunner.features.auth.model.AuthRequest;
import com.apexrunner.features.auth.model.AuthResponse;
import com.apexrunner.features.auth.store.PasswordResetTokenRepository;
import com.apexrunner.features.auth.store.RefreshTokenRepository;
import com.apexrunner.features.auth.store.UserRepository;
import com.apexrunner.shared.exception.ApiException;
import com.apexrunner.shared.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public AuthResponse.Register register(AuthRequest.Register request) {
        if (userRepository.existsByEmail(request.email())) {
            throw ApiException.conflict("AUTH_EMAIL_EXISTS", "이미 사용 중인 이메일입니다");
        }

        User user = User.builder()
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .name(request.name())
                .build();
        userRepository.save(user);

        String accessToken = jwtService.generateAccessToken(user.getId());
        String refreshToken = saveRefreshToken(user);

        return new AuthResponse.Register(user.getId(), accessToken, refreshToken);
    }

    @Transactional
    public AuthResponse.Login login(AuthRequest.Login request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> ApiException.unauthorized("AUTH_INVALID_CREDENTIALS", "이메일 또는 비밀번호가 올바르지 않습니다"));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw ApiException.unauthorized("AUTH_INVALID_CREDENTIALS", "이메일 또는 비밀번호가 올바르지 않습니다");
        }

        String accessToken = jwtService.generateAccessToken(user.getId());
        String refreshToken = saveRefreshToken(user);

        return new AuthResponse.Login(accessToken, refreshToken, jwtService.getAccessTokenExpirySeconds());
    }

    @Transactional
    public void logout(AuthRequest.Logout request) {
        refreshTokenRepository.findByToken(request.refreshToken())
                .ifPresent(refreshTokenRepository::delete);
    }

    @Transactional
    public AuthResponse.TokenRefresh refresh(AuthRequest.RefreshToken request) {
        RefreshToken stored = refreshTokenRepository.findByToken(request.refreshToken())
                .orElseThrow(() -> ApiException.unauthorized("AUTH_INVALID_REFRESH_TOKEN", "유효하지 않은 refresh token입니다"));

        if (stored.isExpired()) {
            refreshTokenRepository.delete(stored);
            throw ApiException.unauthorized("AUTH_REFRESH_TOKEN_EXPIRED", "refresh token이 만료되었습니다");
        }

        String newAccessToken = jwtService.generateAccessToken(stored.getUser().getId());
        return new AuthResponse.TokenRefresh(newAccessToken, jwtService.getAccessTokenExpirySeconds());
    }

    @Transactional
    public void requestPasswordReset(AuthRequest.PasswordResetRequest request) {
        userRepository.findByEmail(request.email()).ifPresent(user -> {
            passwordResetTokenRepository.deleteAllByUserId(user.getId());
            PasswordResetToken resetToken = PasswordResetToken.builder()
                    .user(user)
                    .token(UUID.randomUUID().toString())
                    .expiresAt(Instant.now().plus(1, ChronoUnit.HOURS))
                    .build();
            passwordResetTokenRepository.save(resetToken);
            // 실제 운영에서는 이메일 발송 서비스를 호출
            log.info("비밀번호 재설정 토큰 발급: userId={}, token={}", user.getId(), resetToken.getToken());
        });
    }

    @Transactional
    public void confirmPasswordReset(AuthRequest.PasswordResetConfirm request) {
        PasswordResetToken resetToken = passwordResetTokenRepository.findByToken(request.token())
                .orElseThrow(() -> ApiException.badRequest("AUTH_INVALID_RESET_TOKEN", "유효하지 않은 토큰입니다"));

        if (resetToken.isExpired() || resetToken.isUsed()) {
            throw ApiException.badRequest("AUTH_RESET_TOKEN_EXPIRED", "만료되었거나 이미 사용된 토큰입니다");
        }

        User user = resetToken.getUser();
        user.setPassword(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);

        resetToken.setUsed(true);
        passwordResetTokenRepository.save(resetToken);

        refreshTokenRepository.deleteAllByUserId(user.getId());
    }

    private String saveRefreshToken(User user) {
        String rawToken = jwtService.generateRefreshToken(user.getId());
        RefreshToken entity = RefreshToken.builder()
                .user(user)
                .token(rawToken)
                .expiresAt(Instant.now().plus(30, ChronoUnit.DAYS))
                .build();
        refreshTokenRepository.save(entity);
        return rawToken;
    }
}
