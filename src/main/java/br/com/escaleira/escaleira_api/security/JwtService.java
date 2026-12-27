package br.com.escaleira.escaleira_api.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.function.Function;

@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String secretKey;

    @Value("${jwt.refresh}")
    private String secretRefreshKey;

    @Value("${jwt.expiration}")
    private long expiration;

    @Value("${jwt.expirationRefresh}")
    private long expirationRefresh;

    // Access Token
    public String extractUsername(String token) {
        return extractClaim(token, secretKey, Claims::getSubject);
    }

    public Date extractExpiration(String token) {
        return extractClaim(token, secretKey, Claims::getExpiration);
    }

    public String generateToken(String email) {
        return Jwts.builder()
                .setSubject(email)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getKey(secretKey), SignatureAlgorithm.HS256)
                .compact();
    }

    public boolean isTokenValid(String token, String email) {
        String username = extractUsername(token);
        return username.equals(email) && !isTokenExpired(token, secretKey);
    }

    // Refresh Token
    public String extractUsernameFromRefreshToken(String token) {
        return extractClaim(token, secretRefreshKey, Claims::getSubject);
    }

    public Date extractExpirationFromRefreshToken(String token) {
        return extractClaim(token, secretRefreshKey, Claims::getExpiration);
    }

    public String generateRefreshToken(String email) {
        return Jwts.builder()
                .setSubject(email)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expirationRefresh))
                .signWith(getKey(secretRefreshKey), SignatureAlgorithm.HS256)
                .compact();
    }

    public boolean isRefreshTokenValid(String token, String email) {
        String username = extractUsernameFromRefreshToken(token);
        return username.equals(email) && !isTokenExpired(token, secretRefreshKey);
    }

    private boolean isTokenExpired(String token, String key) {
        return extractExpirationDate(token, key).before(new Date());
    }

    private Date extractExpirationDate(String token, String key) {
        return extractClaim(token, key, Claims::getExpiration);
    }

    private <T> T extractClaim(String token, String key, Function<Claims, T> resolver) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(getKey(key))
                .build()
                .parseClaimsJws(token)
                .getBody();

        return resolver.apply(claims);
    }

    // Chave mínimo 32 caracteres
    private Key getKey(String key) {
        return Keys.hmacShaKeyFor(key.getBytes(StandardCharsets.UTF_8));
    }
}
