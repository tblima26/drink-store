package com.thiago.drink_store.domain.repository;

import java.util.List;
import java.util.Optional;

import com.thiago.drink_store.domain.model.Drink;

/**
 * Porta de saida: o dominio diz O QUE precisa, a infraestrutura decide COMO
 * (hoje MongoDB; amanha poderia ser outro banco sem mudar o dominio).
 */
public interface DrinkRepository {

    Drink save(Drink drink);

    Optional<Drink> findById(String id);

    List<Drink> findAll();

    boolean existsById(String id);

    /** Existe bebida com este nome? (ignora maiusculas/minusculas) */
    boolean existsByName(String name);

    /** Existe OUTRA bebida (id diferente) com este nome? Usado na edicao. */
    boolean existsByNameAndIdNot(String name, String id);

    void deleteById(String id);
}
