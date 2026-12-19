package com.thiago.drink_store.domain.exception;

public class InsufficientStockException extends RuntimeException {

    public InsufficientStockException(String drinkName, int available, int requested) {
        super("Estoque insuficiente de " + drinkName + ": disponível " + available + ", solicitado " + requested);
    }
}
