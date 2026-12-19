package com.thiago.drink_store.web.dto;

import com.thiago.drink_store.domain.model.MovementType;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** Corpo JSON recebido em POST /api/drinks/{id}/movements. */
@Schema(description = "Entrada (IN) ou saída (OUT) de estoque")
public record StockMovementRequest(

        @Schema(description = "IN = entrada, OUT = saída", example = "IN")
        @NotNull(message = "é obrigatório (IN ou OUT)")
        MovementType type,

        @Schema(description = "Quantidade de unidades", example = "24")
        @NotNull(message = "é obrigatório")
        @Min(value = 1, message = "deve ser maior que zero")
        Integer quantity) {
}
