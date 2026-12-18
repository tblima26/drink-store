package com.thiago.drink_store.web.dto;

import java.math.BigDecimal;

import com.thiago.drink_store.domain.model.Drink;

/** JSON devolvido pela API. */
public record DrinkResponse(String id, String name, String description, BigDecimal price, int stock) {

    public static DrinkResponse from(Drink drink) {
        return new DrinkResponse(drink.id(), drink.name(), drink.description(), drink.price(), drink.stock());
    }
}
