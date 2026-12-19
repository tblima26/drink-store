package com.thiago.drink_store.domain.model;

/** Tipo de movimentação de estoque. */
public enum MovementType {
    /** Entrada: mercadoria chegou, o estoque aumenta. */
    IN,
    /** Saída: mercadoria saiu, o estoque diminui. */
    OUT
}
