package com.thiago.drink_store.application;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

import com.thiago.drink_store.domain.exception.DrinkAlreadyExistsException;
import com.thiago.drink_store.domain.exception.DrinkNotFoundException;
import com.thiago.drink_store.domain.model.Drink;
import com.thiago.drink_store.domain.model.DrinkFilter;
import com.thiago.drink_store.domain.model.PageQuery;
import com.thiago.drink_store.domain.model.PageResult;
import com.thiago.drink_store.domain.repository.DrinkRepository;

/**
 * Casos de uso de bebidas. Orquestra o domínio usando apenas a interface
 * DrinkRepository; não conhece Spring, HTTP nem MongoDB.
 * O Spring cria esta classe em infrastructure.config.UseCaseConfig.
 */
public class DrinkService {

    private final DrinkRepository repository;
    private final Clock clock;

    public DrinkService(DrinkRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    public Drink create(String name, String description, BigDecimal price, int stock) {
        Drink drink = Drink.create(name, description, price, stock, now());
        if (repository.existsByName(drink.name())) {
            throw new DrinkAlreadyExistsException(drink.name());
        }
        return repository.save(drink);
    }

    public PageResult<Drink> search(DrinkFilter filter, PageQuery pageQuery) {
        return repository.search(filter, pageQuery);
    }

    public Drink getById(String id) {
        return repository.findById(id).orElseThrow(() -> new DrinkNotFoundException(id));
    }

    public Drink update(String id, String name, String description, BigDecimal price, int stock) {
        Drink updated = getById(id).update(name, description, price, stock, now());
        if (repository.existsByNameAndIdNot(updated.name(), id)) {
            throw new DrinkAlreadyExistsException(updated.name());
        }
        return repository.save(updated);
    }

    public void delete(String id) {
        if (!repository.existsById(id)) {
            throw new DrinkNotFoundException(id);
        }
        repository.deleteById(id);
    }

    /** O MongoDB guarda datas com precisão de milissegundos. */
    private Instant now() {
        return Instant.now(clock).truncatedTo(ChronoUnit.MILLIS);
    }
}
