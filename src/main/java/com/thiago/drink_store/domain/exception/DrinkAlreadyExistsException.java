package com.thiago.drink_store.domain.exception;

public class DrinkAlreadyExistsException extends RuntimeException {

    public DrinkAlreadyExistsException(String name) {
        super("Já existe uma bebida cadastrada com o nome: " + name);
    }
}
