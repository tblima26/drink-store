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

    void deleteById(String id);
}
