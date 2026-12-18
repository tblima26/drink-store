package com.thiago.drink_store.infrastructure.config;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.thiago.drink_store.application.DrinkService;
import com.thiago.drink_store.domain.repository.DrinkRepository;

/** Registra os casos de uso no Spring, mantendo a camada application livre de anotações. */
@Configuration
public class UseCaseConfig {

    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    DrinkService drinkService(DrinkRepository drinkRepository, Clock clock) {
        return new DrinkService(drinkRepository, clock);
    }
}
