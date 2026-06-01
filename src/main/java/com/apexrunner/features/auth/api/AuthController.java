package com.apexrunner.features.auth.api;

import com.apexrunner.features.auth.model.AuthRequest;
import com.apexrunner.features.auth.model.AuthResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse.Register register(@Valid @RequestBody AuthRequest.Register request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse.Login login(@Valid @RequestBody AuthRequest.Login request) {
        return authService.login(request);
    }

    @PostMapping("/logout")
    public Map<String, String> logout(@Valid @RequestBody AuthRequest.Logout request) {
        authService.logout(request);
        return Map.of("message", "로그아웃 되었습니다");
    }

    @PostMapping("/token/refresh")
    public AuthResponse.TokenRefresh refresh(@Valid @RequestBody AuthRequest.RefreshToken request) {
        return authService.refresh(request);
    }

    @PostMapping("/password-reset/request")
    public Map<String, String> requestPasswordReset(@Valid @RequestBody AuthRequest.PasswordResetRequest request) {
        authService.requestPasswordReset(request);
        return Map.of("message", "비밀번호 재설정 이메일이 발송되었습니다");
    }

    @PostMapping("/password-reset/confirm")
    public Map<String, String> confirmPasswordReset(@Valid @RequestBody AuthRequest.PasswordResetConfirm request) {
        authService.confirmPasswordReset(request);
        return Map.of("message", "비밀번호가 변경되었습니다");
    }
}
