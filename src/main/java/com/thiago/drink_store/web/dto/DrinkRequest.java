package com.thiago.drink_store.web.dto;

import java.math.BigDecimal;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Corpo JSON recebido em POST /api/drinks (cadastro). */
@Schema(description = "Dados para cadastrar uma bebida")
public record DrinkRequest(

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
        BigDecimal price,

        @Schema(description = "Estoque inicial (registrado como uma entrada)", example = "10")
        @NotNull(message = "é obrigatório")
        @Min(value = 0, message = "deve ser maior ou igual a 0")
        Integer stock) {
}
