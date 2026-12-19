package com.thiago.drink_store.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Credenciais do admin")
public record LoginRequest(
        @Schema(example = "admin") @NotBlank(message = "é obrigatório") String username,
        @Schema(example = "minha-senha") @NotBlank(message = "é obrigatório") String password) {
}
