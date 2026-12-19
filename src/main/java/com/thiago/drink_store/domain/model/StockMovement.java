package com.thiago.drink_store.domain.model;

import java.time.Instant;

/**
 * Uma entrada ou saída de estoque de uma bebida.
 * Fica registrada para o dashboard somar o que entrou e saiu num período.
 */
public record StockMovement(
        String id,
        String drinkId,
        MovementType type,
        int quantity,
        Instant createdAt) {

    public StockMovement {
        if (drinkId == null || drinkId.isBlank()) {
            throw new IllegalArgumentException("A bebida da movimentação é obrigatória");
        }
        if (type == null) {
            throw new IllegalArgumentException("O tipo da movimentação é obrigatório (IN ou OUT)");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("A quantidade deve ser maior que zero");
        }
    }

    /** Cria uma movimentação nova, ainda sem id (o id é gerado ao salvar). */
    public static StockMovement create(String drinkId, MovementType type, int quantity, Instant now) {
        return new StockMovement(null, drinkId, type, quantity, now);
    }

    /** Quanto o estoque muda: positivo na entrada, negativo na saída. */
    public int stockDelta() {
        return type == MovementType.IN ? quantity : -quantity;
    }
}
