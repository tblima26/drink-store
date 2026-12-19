package com.thiago.drink_store.web.dto;

import java.math.BigDecimal;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Corpo JSON recebido em PUT /api/drinks/{id}.
 * Não tem estoque: ele só muda por POST /api/drinks/{id}/movements.
 */
@Schema(description = "Dados para atualizar uma bebida (o estoque muda só por movimentação)")
public record DrinkUpdateRequest(

        @Schema(description = "Nome da bebida (único, sem diferenciar maiúsculas e acentos)", example = "Coca-Cola")
        @NotBlank(message = "é obrigatório")
        @Size(max = 100, message = "deve ter no máximo 100 caracteres")
        String name,

        @Schema(description = "Descrição livre", example = "Lata 350ml")
        @Size(max = 500, message = "deve ter no máximo 500 caracteres")
        String description,

        @Schema(description = "Preço em reais", example = "5.50")
        @NotNull(message = "é obrigatório")
        @DecimalMin(value = "0.00", message = "deve ser maior ou igual a 0")
        @Digits(integer = 8, fraction = 2, message = "deve ter no máximo 2 casas decimais")
        BigDecimal price) {
}
