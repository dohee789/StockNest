package dev.stocknest.controller;

import dev.stocknest.model.dto.TokenResponseDTO;
import dev.stocknest.service.KakaoService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class KakaoController {

    private final KakaoService kakaoService;

    @Value("${server.frontend-url}")
    private String frontendUrl;

    @GetMapping("/kakaologin")
    public void kakaoLogin(@RequestParam(value = "code") String code, HttpServletResponse response) throws Exception {
        response.sendRedirect(frontendUrl + "/KakaoLogin/" + code);
    }

    @PostMapping("/afterlogin")
    public ResponseEntity<?> afterLogin(@RequestParam(value = "code") String code) {
        try {
            TokenResponseDTO tokenResponse = kakaoService.loginWithKakao(code);
            return ResponseEntity.ok(tokenResponse);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
