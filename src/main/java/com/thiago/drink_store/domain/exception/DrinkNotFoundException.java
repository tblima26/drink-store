package com.thiago.drink_store.domain.exception;

public class DrinkNotFoundException extends RuntimeException {

    public DrinkNotFoundException(String id) {
        super("Bebida nao encontrada: " + id);
    }
}
