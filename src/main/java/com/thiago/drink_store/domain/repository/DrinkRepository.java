package com.thiago.drink_store.domain.repository;

import java.util.Optional;

import com.thiago.drink_store.domain.model.Drink;
import com.thiago.drink_store.domain.model.DrinkFilter;
import com.thiago.drink_store.domain.model.PageQuery;
import com.thiago.drink_store.domain.model.PageResult;

/**
 * Porta de saída: o domínio diz O QUE precisa, a infraestrutura decide COMO
 * (hoje MongoDB; amanhã poderia ser outro banco sem mudar o domínio).
 */
public interface DrinkRepository {

    Drink save(Drink drink);

    Optional<Drink> findById(String id);

    /** Busca paginada, com filtros opcionais. */
    PageResult<Drink> search(DrinkFilter filter, PageQuery pageQuery);

    boolean existsById(String id);

    void deleteById(String id);

    /** Existe bebida com este nome? Ignora maiúsculas/minúsculas e acentos. */
    boolean existsByName(String name);

    /** Existe OUTRA bebida (id diferente) com este nome? Usado na edição. */
    boolean existsByNameAndIdNot(String name, String id);
}
