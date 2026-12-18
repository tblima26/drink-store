package com.thiago.drink_store.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.thiago.drink_store.application.DrinkService;
import com.thiago.drink_store.domain.repository.DrinkRepository;

/** Registra os casos de uso no Spring, mantendo a camada application livre de anotacoes. */
@Configuration
public class UseCaseConfig {

    @Bean
    DrinkService drinkService(DrinkRepository drinkRepository) {
        return new DrinkService(drinkRepository);
    }
}
