package com.thiago.drink_store.infrastructure.persistence;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.thiago.drink_store.domain.model.Drink;
import com.thiago.drink_store.domain.repository.DrinkRepository;

/** Adaptador: implementa a porta do dominio usando Spring Data MongoDB. */
@Repository
public class MongoDrinkRepository implements DrinkRepository {

    private final SpringDataDrinkRepository mongo;

    MongoDrinkRepository(SpringDataDrinkRepository mongo) {
        this.mongo = mongo;
    }

    @Override
    public Drink save(Drink drink) {
        return mongo.save(DrinkDocument.fromDomain(drink)).toDomain();
    }

    @Override
    public Optional<Drink> findById(String id) {
        return mongo.findById(id).map(DrinkDocument::toDomain);
    }

    @Override
    public List<Drink> findAll() {
        return mongo.findAll().stream().map(DrinkDocument::toDomain).toList();
    }

    @Override
    public boolean existsById(String id) {
        return mongo.existsById(id);
    }

    @Override
    public void deleteById(String id) {
        mongo.deleteById(id);
    }
}
