package com.thiago.drink_store.infrastructure.config;

import java.time.Clock;
import java.time.ZoneId;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.thiago.drink_store.application.DashboardService;
import com.thiago.drink_store.application.DrinkService;
import com.thiago.drink_store.domain.repository.DrinkRepository;
import com.thiago.drink_store.domain.repository.StockMovementRepository;

/** Registra os casos de uso no Spring, mantendo a camada application livre de anotações. */
@Configuration
public class UseCaseConfig {

    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    DrinkService drinkService(DrinkRepository drinkRepository, StockMovementRepository movementRepository,
            Clock clock) {
        return new DrinkService(drinkRepository, movementRepository, clock);
    }

    /** O fuso define onde começa e termina cada dia no filtro de período do dashboard. */
    @Bean
    DashboardService dashboardService(DrinkRepository drinkRepository, StockMovementRepository movementRepository,
            Clock clock, @Value("${app.timezone}") ZoneId zone) {
        return new DashboardService(drinkRepository, movementRepository, clock, zone);
    }
}
