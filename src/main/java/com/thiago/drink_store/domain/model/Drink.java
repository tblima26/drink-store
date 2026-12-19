package com.thiago.drink_store.domain.model;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Entidade de domínio: uma bebida vendida pela loja.
 * Não depende de Spring nem de MongoDB; as regras de negócio ficam aqui.
 */
public record Drink(
        String id,
        String name,
        String description,
        BigDecimal price,
        int stock,
        Instant createdAt,
        Instant updatedAt) {

    public Drink {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("O nome da bebida é obrigatório");
        }
        if (price == null || price.signum() < 0) {
            throw new IllegalArgumentException("O preço deve ser maior ou igual a zero");
        }
        if (stock < 0) {
            throw new IllegalArgumentException("O estoque não pode ser negativo");
        }
        name = name.trim();
    }

    /** Cria uma bebida nova, ainda sem id (o id é gerado ao salvar). */
    public static Drink create(String name, String description, BigDecimal price, int stock, Instant now) {
        return new Drink(null, name, description, price, stock, now, now);
    }

    /**
     * Devolve uma cópia com os dados atualizados, mantendo o id, o estoque e a data de criação.
     * O estoque não muda aqui: só por entrada ou saída (StockMovement).
     */
    public Drink update(String name, String description, BigDecimal price, Instant now) {
        return new Drink(id, name, description, price, stock, createdAt, now);
    }
}
