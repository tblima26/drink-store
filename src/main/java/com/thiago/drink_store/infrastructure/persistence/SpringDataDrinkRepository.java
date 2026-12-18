package com.thiago.drink_store.infrastructure.persistence;

import org.springframework.data.mongodb.repository.MongoRepository;

/** Repositorio do Spring Data: a implementacao e gerada automaticamente. */
interface SpringDataDrinkRepository extends MongoRepository<DrinkDocument, String> {

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, String id);
}
