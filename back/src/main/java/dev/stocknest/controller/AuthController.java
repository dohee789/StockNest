package dev.stocknest.controller;

import dev.stocknest.config.JwtConfig;
import dev.stocknest.model.dto.TokenResponseDTO;
import dev.stocknest.model.entity.RefreshToken;
import dev.stocknest.repository.RefreshTokenRepository;
import dev.stocknest.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final JwtUtil jwtUtil;
    private final JwtConfig jwtConfig;
    private final RefreshTokenRepository refreshTokenRepository;

    @PostMapping("/refresh")
    @Transactional
    public ResponseEntity<?> refreshToken(@RequestBody Map<String, String> request) {
        String refreshTokenStr = request.get("refreshToken");
        if (refreshTokenStr == null || !jwtUtil.validateToken(refreshTokenStr)) {
            return ResponseEntity.status(401).body("유효하지 않은 리프레시 토큰입니다.");
        }

        RefreshToken storedToken = refreshTokenRepository.findByToken(refreshTokenStr)
                .orElse(null);
        if (storedToken == null || storedToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            return ResponseEntity.status(401).body("만료된 리프레시 토큰입니다.");
        }

        String customerId = jwtUtil.getCustomerIdFromToken(refreshTokenStr);
        String newAccessToken = jwtUtil.generateAccessToken(customerId, "");
        String newRefreshToken = jwtUtil.generateRefreshToken(customerId);

        storedToken.setToken(newRefreshToken);
        storedToken.setExpiresAt(LocalDateTime.now().plusSeconds(jwtConfig.getRefreshTokenExpiration() / 1000));
        refreshTokenRepository.save(storedToken);

        return ResponseEntity.ok(TokenResponseDTO.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .customerId(customerId)
                .build());
    }
}
