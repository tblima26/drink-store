package com.thiago.drink_store.web.dto;

import java.math.BigDecimal;
import java.time.Instant;

import com.thiago.drink_store.domain.model.Drink;

import io.swagger.v3.oas.annotations.media.Schema;

/** JSON devolvido pela API. */
@Schema(description = "Uma bebida do catálogo")
public record DrinkResponse(
        @Schema(example = "6b25aa029285844f988f99f7") String id,
        @Schema(example = "Coca-Cola") String name,
        @Schema(example = "Lata 350ml") String description,
        @Schema(example = "5.50") BigDecimal price,
        @Schema(example = "10") int stock,
        @Schema(description = "Data de cadastro (UTC)") Instant createdAt,
        @Schema(description = "Data da última alteração (UTC)") Instant updatedAt) {

    public static DrinkResponse from(Drink drink) {
        return new DrinkResponse(drink.id(), drink.name(), drink.description(), drink.price(),
                drink.stock(), drink.createdAt(), drink.updatedAt());
    }
}
