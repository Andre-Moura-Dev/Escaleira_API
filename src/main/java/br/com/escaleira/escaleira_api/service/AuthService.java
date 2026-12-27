package br.com.escaleira.escaleira_api.service;

import br.com.escaleira.escaleira_api.dto.LoginRequestDTO;
import br.com.escaleira.escaleira_api.dto.LoginResponseDTO;
import br.com.escaleira.escaleira_api.dto.RefreshTokenDTO;
import br.com.escaleira.escaleira_api.exceptions.DefaultExceptionHandler;
import br.com.escaleira.escaleira_api.entity.UsuarioEntity;
import br.com.escaleira.escaleira_api.repository.UsuarioRepository;
import br.com.escaleira.escaleira_api.security.JwtService;
import br.com.escaleira.escaleira_api.security.TokenBlackLIstService;
import io.jsonwebtoken.JwtException;
import org.springframework.beans.factory.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Locale;

@Service
public class AuthService {

    private static final String MSG_REFRESH_INVALIDO = "Operação Inválida! Refresh token inválido ou expirado.";

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private TokenBlackLIstService tokenBlackLIstService;

    // Efetuar Login
    public LoginResponseDTO login(LoginRequestDTO loginRequestDTO) throws DefaultExceptionHandler {
        try {

            if (loginRequestDTO == null
                    || loginRequestDTO.getEmail() == null
                    || loginRequestDTO.getEmail().isBlank()) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Campo email é obrigatório."
                );
            }

            if (loginRequestDTO.getSenha() == null || loginRequestDTO.getSenha().isBlank()) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Campo senha é obrigatório."
                );
            }

            String email = normalizarEmail(loginRequestDTO.getEmail());

            UsuarioEntity usuario = usuarioRepository.findByEmailIgnoreCase(email)
                    .orElse(null);

            // Mesma mensagem para e-mail inexistente e senha errada
            if (usuario == null || !passwordEncoder.matches(loginRequestDTO.getSenha(), usuario.getSenha())) {
                throw new DefaultExceptionHandler(
                        HttpStatus.UNAUTHORIZED.value(),
                        "Operação Inválida! E-mail ou senha incorretos."
                );
            }

            // Só informa que está inativo depois de acertar a senha
            if (!Boolean.TRUE.equals(usuario.getAtivo())) {
                throw new DefaultExceptionHandler(
                        HttpStatus.UNAUTHORIZED.value(),
                        "Operação Inválida! Usuário inativo."
                );
            }

            return montarResposta(usuario);

        } catch (Exception e) {
            if (e instanceof DefaultExceptionHandler) {
                throw e;
            } else {
                throw new DefaultExceptionHandler(e);
            }
        }
    }

    // Renova os tokens a partir do refresh token
    public LoginResponseDTO refresh(RefreshTokenDTO refreshTokenDTO) throws DefaultExceptionHandler {
        try {

            if (refreshTokenDTO == null
                    || refreshTokenDTO.getRefreshToken() == null
                    || refreshTokenDTO.getRefreshToken().isBlank()) {
                throw new DefaultExceptionHandler(
                        HttpStatus.BAD_REQUEST.value(),
                        "Operação Inválida! Campo refresh token é obrigatório."
                );
            }

            String refreshToken = refreshTokenDTO.getRefreshToken();

            if (tokenBlackLIstService.estaRevogado(refreshToken)) {
                throw new DefaultExceptionHandler(HttpStatus.UNAUTHORIZED.value(), MSG_REFRESH_INVALIDO);
            }

            String email;
            Date expiracao;

            try {
                email = jwtService.extractUsernameFromRefreshToken(refreshToken);
                expiracao = jwtService.extractExpirationFromRefreshToken(refreshToken);
            } catch (JwtException | IllegalArgumentException ex) {
                throw new DefaultExceptionHandler(HttpStatus.UNAUTHORIZED.value(), MSG_REFRESH_INVALIDO);
            }

            UsuarioEntity usuario = usuarioRepository.findByEmail(email)
                    .orElseThrow(() -> new DefaultExceptionHandler(
                            HttpStatus.UNAUTHORIZED.value(),
                            MSG_REFRESH_INVALIDO
                    ));

            if (!jwtService.isRefreshTokenValid(refreshToken, usuario.getEmail())) {
                throw new DefaultExceptionHandler(HttpStatus.UNAUTHORIZED.value(), MSG_REFRESH_INVALIDO);
            }

            // Usuário inativo não renova a sessão
            if (!Boolean.TRUE.equals(usuario.getAtivo())) {
                throw new DefaultExceptionHandler(HttpStatus.UNAUTHORIZED.value(), MSG_REFRESH_INVALIDO);
            }

            // Refresh token é de uso único (rotação)
            tokenBlackLIstService.revogarTokens(refreshToken, expiracao);

            return montarResposta(usuario);

        } catch (Exception e) {
            if (e instanceof DefaultExceptionHandler) {
                throw e;
            } else {
                throw new DefaultExceptionHandler(e);
            }
        }
    }

    public void logout(String authorization, RefreshTokenDTO refreshTokenDTO) throws DefaultExceptionHandler {
        try {

            if (authorization != null && authorization.startsWith("Bearer ")) {

                String accessToken = authorization.substring(7);

                try {
                    tokenBlackLIstService.revogarTokens(accessToken, jwtService.extractExpiration(accessToken));
                } catch (JwtException | IllegalArgumentException ex) {
                    // Token inválido
                }
            }

            if (refreshTokenDTO != null
                    && refreshTokenDTO.getRefreshToken() != null
                    && !refreshTokenDTO.getRefreshToken().isBlank()) {

                String refreshToken = refreshTokenDTO.getRefreshToken();

                try {
                    tokenBlackLIstService.revogarTokens(refreshToken, jwtService.extractExpirationFromRefreshToken(refreshToken));
                } catch (JwtException | IllegalArgumentException ex) {
                    // Refresh token inválido
                }
            }

        } catch (Exception e) {
            if (e instanceof DefaultExceptionHandler) {
                throw e;
            } else {
                throw new DefaultExceptionHandler(e);
            }
        }
    }

    private LoginResponseDTO montarResposta(UsuarioEntity usuario) {
        return LoginResponseDTO.builder()
                .accessToken(jwtService.generateToken(usuario.getEmail()))
                .refreshToken(jwtService.generateRefreshToken(usuario.getEmail()))
                .idUsuario(usuario.getIdUsuario())
                .tipoUsuario(usuario.getTipoUsuario())
                .build();
    }

    private String normalizarEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}