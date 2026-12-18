package com.thiago.drink_store.domain.model;

import java.math.BigDecimal;

/**
 * Entidade de dominio: uma bebida vendida pela loja.
 * Nao depende de Spring nem de MongoDB; as regras de negocio ficam aqui.
 */
public record Drink(String id, String name, String description, BigDecimal price, int stock) {

    public Drink {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("O nome da bebida e obrigatorio");
        }
        if (price == null || price.signum() < 0) {
            throw new IllegalArgumentException("O preco deve ser maior ou igual a zero");
        }
        if (stock < 0) {
            throw new IllegalArgumentException("O estoque nao pode ser negativo");
        }
        name = name.trim();
    }

    /** Cria uma bebida nova, ainda sem id (o id e gerado ao salvar). */
    public static Drink create(String name, String description, BigDecimal price, int stock) {
        return new Drink(null, name, description, price, stock);
    }

    /** Devolve uma copia com os dados atualizados, mantendo o mesmo id. */
    public Drink update(String name, String description, BigDecimal price, int stock) {
        return new Drink(id, name, description, price, stock);
    }
}
