package com.thiago.drink_store.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Token a ser enviado no header Authorization: Bearer <accessToken>")
public record LoginResponse(
        @Schema(description = "Token JWT", example = "eyJhbGciOiJIUzI1NiJ9...") String accessToken,
        @Schema(description = "Tipo do token", example = "Bearer") String tokenType,
        @Schema(description = "Segundos até o token expirar", example = "3600") long expiresIn) {
}
