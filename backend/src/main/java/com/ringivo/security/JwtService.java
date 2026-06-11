package com.ringivo.security;

import com.ringivo.config.JwtProperties;
import com.ringivo.entity.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@Service
public class JwtService {
    private final JwtProperties properties;
    private final SecretKey key;

    public JwtService(JwtProperties properties) {
        this.properties = properties;
        this.key = Keys.hmacShaKeyFor(properties.secret().getBytes(StandardCharsets.UTF_8));
    }

    public String createAccessToken(UserPrincipal principal) {
        Instant now = Instant.now();
        return Jwts.builder()
                .issuer(properties.issuer())
                .subject(principal.email())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(properties.accessTokenMinutes() * 60)))
                .claim("userId", principal.id().toString())
                .claim("clinicId", principal.clinicId() == null ? null : principal.clinicId().toString())
                .claim("role", principal.role().name())
                .signWith(key)
                .compact();
    }

    public Claims parse(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public UUID userId(Claims claims) {
        return UUID.fromString(claims.get("userId", String.class));
    }

    public UUID clinicId(Claims claims) {
        String value = claims.get("clinicId", String.class);
        return value == null ? null : UUID.fromString(value);
    }

    public Role role(Claims claims) {
        return Role.valueOf(claims.get("role", String.class));
    }
}
