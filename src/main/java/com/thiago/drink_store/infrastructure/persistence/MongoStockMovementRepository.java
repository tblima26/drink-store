package com.thiago.drink_store.infrastructure.persistence;

import static org.springframework.data.mongodb.core.aggregation.Aggregation.group;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.match;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.newAggregation;

import java.time.Instant;

import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Repository;

import com.thiago.drink_store.domain.model.MovementTotals;
import com.thiago.drink_store.domain.model.MovementType;
import com.thiago.drink_store.domain.model.StockMovement;
import com.thiago.drink_store.domain.repository.StockMovementRepository;

/** Adaptador: grava e soma as movimentações de estoque no MongoDB. */
@Repository
public class MongoStockMovementRepository implements StockMovementRepository {

    private final MongoTemplate mongoTemplate;

    MongoStockMovementRepository(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public StockMovement save(StockMovement movement) {
        return StockMovementDocument.toDomain(mongoTemplate.insert(StockMovementDocument.fromDomain(movement)));
    }

    /** Agrupa por tipo e soma as quantidades: { _id: "IN", total: 120 }, { _id: "OUT", total: 45 }. */
    @Override
    public MovementTotals totalsBetween(Instant from, Instant toExclusive) {
        Aggregation aggregation = newAggregation(
                match(Criteria.where("createdAt").gte(from).lt(toExclusive)),
                group("type").sum("quantity").as("total"));

        long entries = 0;
        long exits = 0;
        for (Document row : mongoTemplate.aggregate(aggregation, StockMovementDocument.class, Document.class)) {
            long total = ((Number) row.get("total")).longValue();
            if (MovementType.IN.name().equals(row.get("_id"))) {
                entries = total;
            } else if (MovementType.OUT.name().equals(row.get("_id"))) {
                exits = total;
            }
        }
        return new MovementTotals(entries, exits);
    }
}
