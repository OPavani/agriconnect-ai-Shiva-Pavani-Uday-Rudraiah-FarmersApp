package com.agriconnect.common.security;

import com.agriconnect.common.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class JwtTokenProvider {

    private final SecretKey signingKey;
    private final JwtProperties jwtProperties;

    public JwtTokenProvider(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
        byte[] keyBytes = Decoders.BASE64.decode(jwtProperties.secret());
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
    }

    public String generateAccessToken(UUID userId, String phoneNumber, Set<String> roles) {
        Instant now = Instant.now();
        Instant expiry = now.plus(jwtProperties.accessTokenExpiryMinutes(), ChronoUnit.MINUTES);

        return Jwts.builder()
                .subject(userId.toString())
                .issuer(jwtProperties.issuer())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiry))
                .claim("phone", phoneNumber)
                .claim("roles", roles)
                .signWith(signingKey)
                .compact();
    }

    public UserPrincipal parseAccessToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(signingKey)
                .requireIssuer(jwtProperties.issuer())
                .build()
                .parseSignedClaims(token)
                .getPayload();

        UUID userId = UUID.fromString(claims.getSubject());
        String phone = claims.get("phone", String.class);
        Object rawRoles = claims.get("roles");
        Set<String> roles = Set.of();
        if (rawRoles instanceof List<?> list) {
            roles = list.stream().map(String::valueOf).collect(Collectors.toSet());
        }
        return new UserPrincipal(userId, phone, roles);
    }

    public long accessTokenExpirySeconds() {
        return jwtProperties.accessTokenExpiryMinutes() * 60L;
    }

    public Instant refreshTokenExpiry() {
        return Instant.now().plus(jwtProperties.refreshTokenExpiryDays(), ChronoUnit.DAYS);
    }
}
