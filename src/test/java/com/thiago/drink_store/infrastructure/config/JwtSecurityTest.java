package com.thiago.drink_store.infrastructure.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

import javax.crypto.SecretKey;

import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;

import com.thiago.drink_store.infrastructure.security.JwtTokenService;

/** Testa a geração e a validação do token sem subir o Spring nem o MongoDB. */
class JwtSecurityTest {

    private static final String SECRET = "chave-de-teste-com-pelo-menos-32-caracteres";

    private final SecurityConfig config = new SecurityConfig();
    private final SecretKey key = config.jwtSecretKey(SECRET);
    private final JwtDecoder decoder = config.jwtDecoder(key);

    @Test
    void issuedTokenIsValidAndCarriesTheUser() {
        JwtTokenService service = config.jwtTokenService(config.jwtEncoder(key), Duration.ofHours(1));

        JwtTokenService.IssuedToken token = service.issue("admin");
        Jwt jwt = decoder.decode(token.value());

        assertEquals("admin", jwt.getSubject());
        assertEquals(JwtTokenService.ISSUER, jwt.getClaimAsString("iss"));
        assertEquals(3600, token.expiresInSeconds());
    }

    @Test
    void rejectsTokenSignedWithAnotherKey() {
        SecretKey otherKey = config.jwtSecretKey("outra-chave-com-pelo-menos-32-caracteres!!");
        String token = config.jwtTokenService(config.jwtEncoder(otherKey), Duration.ofHours(1))
                .issue("admin").value();

        assertThrows(JwtException.class, () -> decoder.decode(token));
    }

    @Test
    void rejectsExpiredToken() {
        Clock twoHoursAgo = Clock.fixed(Instant.now().minus(Duration.ofHours(2)), ZoneOffset.UTC);
        String token = new JwtTokenService(config.jwtEncoder(key), Duration.ofHours(1), twoHoursAgo)
                .issue("admin").value();

        assertThrows(JwtException.class, () -> decoder.decode(token));
    }

    @Test
    void rejectsShortSecret() {
        assertThrows(IllegalStateException.class, () -> config.jwtSecretKey("curta"));
    }
}
