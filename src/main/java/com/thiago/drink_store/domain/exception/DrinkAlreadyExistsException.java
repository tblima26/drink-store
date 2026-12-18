package com.thiago.drink_store.domain.exception;

public class DrinkAlreadyExistsException extends RuntimeException {

    public DrinkAlreadyExistsException(String name) {
        super("Ja existe uma bebida cadastrada com o nome: " + name);
    }
}
