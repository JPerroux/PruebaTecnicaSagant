package com.sagant.pruebatecnica.application.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class JwtTokenService {

    private final JwtEncoder jwtEncoder;
    private final String username;
    private final String password;
    private final long expiresInMinutes;

    public JwtTokenService(
            JwtEncoder jwtEncoder,
            @Value("${app.security.auth.username}") String username,
            @Value("${app.security.auth.password}") String password,
            @Value("${app.security.jwt.expires-in-minutes}") long expiresInMinutes
    ) {
        this.jwtEncoder = jwtEncoder;
        this.username = username;
        this.password = password;
        this.expiresInMinutes = expiresInMinutes;
    }

    public boolean isValidCredential(String username, String password) {
        return this.username.equals(username) && this.password.equals(password);
    }

    public String generate(String subject) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("prueba-tecnica-sagant")
                .issuedAt(now)
                .expiresAt(now.plus(expiresInMinutes, ChronoUnit.MINUTES))
                .subject(subject)
                .claim("scope", "notifications:write")
                .build();
        JwsHeader header = JwsHeader.with(() -> "HS256").build();
        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}
