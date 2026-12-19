package com.thiago.drink_store.infrastructure.persistence;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import com.thiago.drink_store.domain.model.MovementType;
import com.thiago.drink_store.domain.model.StockMovement;

/** Formato da movimentação no MongoDB (coleção "stock_movements"). */
@Document(collection = "stock_movements")
public record StockMovementDocument(
        @Id String id,
        String drinkId,
        MovementType type,
        int quantity,
        Instant createdAt) {

    static StockMovementDocument fromDomain(StockMovement movement) {
        return new StockMovementDocument(movement.id(), movement.drinkId(), movement.type(),
                movement.quantity(), movement.createdAt());
    }

    static StockMovement toDomain(StockMovementDocument document) {
        return new StockMovement(document.id(), document.drinkId(), document.type(),
                document.quantity(), document.createdAt());
    }
}
