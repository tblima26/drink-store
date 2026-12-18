package com.thiago.drink_store.domain.model;

import java.util.Arrays;
import java.util.StringJoiner;

/** Campos pelos quais a listagem de bebidas pode ser ordenada. */
public enum DrinkSortField {
    NAME("name"),
    PRICE("price"),
    STOCK("stock"),
    CREATED_AT("createdAt"),
    UPDATED_AT("updatedAt");

    private final String apiName;

    DrinkSortField(String apiName) {
        this.apiName = apiName;
    }

    public String apiName() {
        return apiName;
    }

    /** Converte o valor recebido na API (ex.: "price") para o enum. */
    public static DrinkSortField fromApiName(String value) {
        return Arrays.stream(values())
                .filter(f -> f.apiName.equalsIgnoreCase(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Ordenação inválida: '" + value + "'. Use um destes: " + allowedValues()));
    }

    public static String allowedValues() {
        StringJoiner joiner = new StringJoiner(", ");
        for (DrinkSortField field : values()) {
            joiner.add(field.apiName);
        }
        return joiner.toString();
    }
}
