package com.thiago.drink_store.infrastructure.security;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;

/**
 * Gera o token JWT entregue ao front depois do login.
 * O token é assinado com HS256 e a mesma chave secreta (JWT_SECRET) é usada para validá-lo.
 */
public class JwtTokenService {

    public static final String ISSUER = "drink-store";

    private final JwtEncoder encoder;
    private final Duration expiration;
    private final Clock clock;

    public JwtTokenService(JwtEncoder encoder, Duration expiration, Clock clock) {
        this.encoder = encoder;
        this.expiration = expiration;
        this.clock = clock;
    }

    public IssuedToken issue(String username) {
        Instant now = clock.instant();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(ISSUER)
                .subject(username)
                .issuedAt(now)
                .expiresAt(now.plus(expiration))
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new IssuedToken(token, expiration.toSeconds());
    }

    /** O token e quantos segundos ele vale. */
    public record IssuedToken(String value, long expiresInSeconds) {
    }
}
