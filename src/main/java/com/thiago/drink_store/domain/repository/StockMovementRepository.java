package com.thiago.drink_store.domain.repository;

import java.time.Instant;

import com.thiago.drink_store.domain.model.MovementTotals;
import com.thiago.drink_store.domain.model.StockMovement;

/** Porta de saída das movimentações de estoque. */
public interface StockMovementRepository {

    StockMovement save(StockMovement movement);

    /** Soma as entradas e as saídas com data em [from, to). */
    MovementTotals totalsBetween(Instant from, Instant toExclusive);
}
