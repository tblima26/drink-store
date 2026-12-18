package com.thiago.drink_store.infrastructure.persistence;

import org.springframework.data.mongodb.repository.MongoRepository;

interface SpringDataDrinkRepository extends MongoRepository<DrinkDocument, String> {
}
