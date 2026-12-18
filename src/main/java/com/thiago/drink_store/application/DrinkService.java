package com.thiago.drink_store.application;

import java.math.BigDecimal;
import java.util.List;

import com.thiago.drink_store.domain.exception.DrinkAlreadyExistsException;
import com.thiago.drink_store.domain.exception.DrinkNotFoundException;
import com.thiago.drink_store.domain.model.Drink;
import com.thiago.drink_store.domain.repository.DrinkRepository;

/**
 * Casos de uso de bebidas. Orquestra o dominio usando apenas a interface
 * DrinkRepository; nao conhece Spring, HTTP nem MongoDB.
 * O Spring cria esta classe em infrastructure.config.UseCaseConfig.
 */
public class DrinkService {

    private final DrinkRepository repository;

    public DrinkService(DrinkRepository repository) {
        this.repository = repository;
    }

    public Drink create(String name, String description, BigDecimal price, int stock) {
        Drink drink = Drink.create(name, description, price, stock);
        if (repository.existsByName(drink.name())) {
            throw new DrinkAlreadyExistsException(drink.name());
        }
        return repository.save(drink);
    }

    public List<Drink> listAll() {
        return repository.findAll();
    }

    public Drink getById(String id) {
        return repository.findById(id).orElseThrow(() -> new DrinkNotFoundException(id));
    }

    public Drink update(String id, String name, String description, BigDecimal price, int stock) {
        Drink updated = getById(id).update(name, description, price, stock);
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
}
