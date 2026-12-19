package com.thiago.drink_store.domain.repository;

import java.time.Instant;
import java.util.Optional;

import com.thiago.drink_store.domain.model.Drink;
import com.thiago.drink_store.domain.model.DrinkFilter;
import com.thiago.drink_store.domain.model.InventoryTotals;
import com.thiago.drink_store.domain.model.PageQuery;
import com.thiago.drink_store.domain.model.PageResult;

/**
 * Porta de saída: o domínio diz O QUE precisa, a infraestrutura decide COMO
 * (hoje MongoDB; amanhã poderia ser outro banco sem mudar o domínio).
 */
public interface DrinkRepository {

    /** Salva uma bebida nova. */
    Drink save(Drink drink);

    /**
     * Atualiza nome, descrição, preço e data de alteração de uma bebida existente.
     * Não mexe no estoque. Vazio se a bebida não existir mais.
     */
    Optional<Drink> update(Drink drink);

    /**
     * Soma {@code delta} ao estoque numa operação só (atômica).
     * Se o delta for negativo, só altera quando houver estoque suficiente.
     * Vazio se a bebida não existir ou o estoque não for suficiente.
     */
    Optional<Drink> changeStock(String id, int delta, Instant now);

    /** Totais do estoque atual, para o dashboard. */
    InventoryTotals inventoryTotals();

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
