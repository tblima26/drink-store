package com.thiago.drink_store.infrastructure.persistence;

import java.math.BigDecimal;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

import com.thiago.drink_store.domain.model.Drink;

/** Formato da bebida no MongoDB (colecao "drinks"). */
@Document(collection = "drinks")
public record DrinkDocument(
        @Id String id,
        String name,
        String description,
        @Field(targetType = FieldType.DECIMAL128) BigDecimal price,
        int stock) {

    static DrinkDocument fromDomain(Drink drink) {
        return new DrinkDocument(drink.id(), drink.name(), drink.description(), drink.price(), drink.stock());
    }

    static Drink toDomain(DrinkDocument document) {
        return new Drink(document.id(), document.name(), document.description(),
                document.price(), document.stock());
    }
}
