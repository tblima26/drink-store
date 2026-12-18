package com.thiago.drink_store.domain.model;

/**
 * Qual página buscar e em que ordem.
 *
 * @param page      número da página, começando em 0
 * @param size      itens por página (1 a {@value #MAX_SIZE})
 * @param sortBy    campo de ordenação
 * @param ascending true = crescente; false = decrescente
 */
public record PageQuery(int page, int size, DrinkSortField sortBy, boolean ascending) {

    public static final int MAX_SIZE = 100;

    public PageQuery {
        if (page < 0) {
            throw new IllegalArgumentException("A página deve ser maior ou igual a 0");
        }
        if (size < 1 || size > MAX_SIZE) {
            throw new IllegalArgumentException("O tamanho da página deve estar entre 1 e " + MAX_SIZE);
        }
        if (sortBy == null) {
            sortBy = DrinkSortField.NAME;
        }
    }
}
