package com.thiago.drink_store.application;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.thiago.drink_store.domain.model.MovementTotals;
import com.thiago.drink_store.domain.model.MovementType;
import com.thiago.drink_store.domain.model.StockMovement;
import com.thiago.drink_store.domain.repository.StockMovementRepository;

/** Guarda as movimentações numa lista, no lugar do MongoDB. */
class InMemoryStockMovementRepository implements StockMovementRepository {

    final List<StockMovement> saved = new ArrayList<>();

    @Override
    public StockMovement save(StockMovement movement) {
        StockMovement withId = new StockMovement(UUID.randomUUID().toString(), movement.drinkId(),
                movement.type(), movement.quantity(), movement.createdAt());
        saved.add(withId);
        return withId;
    }

    @Override
    public MovementTotals totalsBetween(Instant from, Instant toExclusive) {
        List<StockMovement> inPeriod = saved.stream()
                .filter(m -> !m.createdAt().isBefore(from) && m.createdAt().isBefore(toExclusive))
                .toList();
        return new MovementTotals(sum(inPeriod, MovementType.IN), sum(inPeriod, MovementType.OUT));
    }

    private static long sum(List<StockMovement> movements, MovementType type) {
        return movements.stream().filter(m -> m.type() == type).mapToLong(StockMovement::quantity).sum();
    }
}
