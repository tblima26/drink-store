package com.thiago.drink_store.domain.model;

import java.math.BigDecimal;

/**
 * Critérios de busca de bebidas. Todos são opcionais (null = não filtra).
 *
 * @param name     parte do nome (sem diferenciar maiúsculas e minúsculas)
 * @param minPrice preço mínimo
 * @param maxPrice preço máximo
 * @param inStock  true = só com estoque; false = só sem estoque
 */
public record DrinkFilter(String name, BigDecimal minPrice, BigDecimal maxPrice, Boolean inStock) {

    public static final DrinkFilter NONE = new DrinkFilter(null, null, null, null);

    public DrinkFilter {
        if (name != null && name.isBlank()) {
            name = null;
        }
        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            throw new IllegalArgumentException("O preço mínimo não pode ser maior que o preço máximo");
        }
    }
}
