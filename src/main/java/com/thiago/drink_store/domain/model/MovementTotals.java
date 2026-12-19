package com.thiago.drink_store.domain.model;

/**
 * Soma das quantidades movimentadas num período.
 *
 * @param entries unidades que entraram
 * @param exits   unidades que saíram
 */
public record MovementTotals(long entries, long exits) {

    public static final MovementTotals EMPTY = new MovementTotals(0, 0);
}
