package com.thiago.drink_store.domain.model;

import java.math.BigDecimal;

/**
 * Totais do estoque atual.
 *
 * @param products   quantas bebidas estão cadastradas
 * @param units      soma do estoque de todas as bebidas
 * @param value      soma de preço × estoque
 * @param outOfStock quantas bebidas estão com estoque zero
 */
public record InventoryTotals(long products, long units, BigDecimal value, long outOfStock) {

    public static final InventoryTotals EMPTY = new InventoryTotals(0, 0, BigDecimal.ZERO, 0);
}
