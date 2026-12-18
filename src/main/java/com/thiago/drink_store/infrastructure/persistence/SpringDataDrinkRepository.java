package com.thiago.drink_store.infrastructure.persistence;

import org.springframework.data.mongodb.repository.MongoRepository;

/** Repositório do Spring Data: a implementação é gerada automaticamente. */
interface SpringDataDrinkRepository extends MongoRepository<DrinkDocument, String> {
}
