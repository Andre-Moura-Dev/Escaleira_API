package br.com.escaleira.escaleira_api.controller;

import br.com.escaleira.escaleira_api.dto.LoginRequestDTO;
import br.com.escaleira.escaleira_api.dto.LoginResponseDTO;
import br.com.escaleira.escaleira_api.dto.RefreshTokenDTO;
import br.com.escaleira.escaleira_api.exceptions.DefaultExceptionHandler;
import br.com.escaleira.escaleira_api.service.AuthService;
import org.springframework.beans.factory.annotation.*;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final String REFRESH_COOKIE = "refresh_token";

    // O cookie só é enviado pelo navegador para /api/auth/* (login, refresh e logout)
    private static final String COOKIE_PATH = "/api/auth";

    @Autowired
    private AuthService authService;

    @Value("${jwt.expirationRefresh}")
    private long expirationRefresh;

    // Em produção: true (exige HTTPS)
    @Value("${app.cookie.secure:true}")
    private boolean cookieSecure;

    // Lax funciona quando front e API são do mesmo "site" (ex.: localhost:4200 e localhost:8080,
    // ou app.seudominio.com e api.seudominio.com)
    @Value("${app.cookie.same-site:Lax}")
    private String cookieSameSite;

    @PostMapping(value = "/login")
    public ResponseEntity<LoginResponseDTO> login(@RequestBody LoginRequestDTO request) throws DefaultExceptionHandler {
        LoginResponseDTO resposta = authService.login(request);
        return respostaComCookie(resposta);
    }

    @PostMapping(value = "/refresh")
    public ResponseEntity<LoginResponseDTO> refresh(
            @CookieValue(name = REFRESH_COOKIE, required = false) String refreshToken) throws DefaultExceptionHandler {

        RefreshTokenDTO dto = new RefreshTokenDTO();
        dto.setRefreshToken(refreshToken);

        LoginResponseDTO resposta = authService.refresh(dto);
        return respostaComCookie(resposta);
    }

    @PostMapping(value = "/logout")
    public ResponseEntity<Void> logout(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @CookieValue(name = REFRESH_COOKIE, required = false) String refreshToken) throws DefaultExceptionHandler {

        RefreshTokenDTO dto = new RefreshTokenDTO();
        dto.setRefreshToken(refreshToken);

        authService.logout(authorization, dto);

        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, criarCookie("", Duration.ZERO).toString())
                .build();
    }

    // O refresh token vai SÓ no cookie HttpOnly; sai do corpo da resposta para o JavaScript nunca enxergá-lo
    private ResponseEntity<LoginResponseDTO> respostaComCookie(LoginResponseDTO resposta) {
        ResponseCookie cookie = criarCookie(resposta.getRefreshToken(), Duration.ofMillis(expirationRefresh));
        resposta.setRefreshToken(null);

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(resposta);
    }

    private ResponseCookie criarCookie(String valor, Duration duracao) {
        return ResponseCookie.from(REFRESH_COOKIE, valor)
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite(cookieSameSite)
                .path(COOKIE_PATH)
                .maxAge(duracao)
                .build();
    }
}