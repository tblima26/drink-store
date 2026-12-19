package com.thiago.drink_store.application;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

import com.thiago.drink_store.domain.model.DashboardSummary;
import com.thiago.drink_store.domain.repository.DrinkRepository;
import com.thiago.drink_store.domain.repository.StockMovementRepository;

/** Monta os números do dashboard. */
public class DashboardService {

    private final DrinkRepository drinkRepository;
    private final StockMovementRepository movementRepository;
    private final Clock clock;
    private final ZoneId zone;

    /**
     * @param zone fuso usado para saber onde começa e termina cada dia do período
     */
    public DashboardService(DrinkRepository drinkRepository, StockMovementRepository movementRepository,
            Clock clock, ZoneId zone) {
        this.drinkRepository = drinkRepository;
        this.movementRepository = movementRepository;
        this.clock = clock;
        this.zone = zone;
    }

    /**
     * @param from primeiro dia do período (inclusive); null = dia 1 do mês atual
     * @param to   último dia do período (inclusive); null = hoje
     */
    public DashboardSummary summary(LocalDate from, LocalDate to) {
        LocalDate today = LocalDate.now(clock.withZone(zone));
        LocalDate start = from != null ? from : today.withDayOfMonth(1);
        LocalDate end = to != null ? to : today;
        if (start.isAfter(end)) {
            throw new IllegalArgumentException("A data inicial não pode ser depois da data final");
        }

        Instant startInstant = start.atStartOfDay(zone).toInstant();
        Instant endExclusive = end.plusDays(1).atStartOfDay(zone).toInstant();

        return new DashboardSummary(
                drinkRepository.inventoryTotals(),
                start,
                end,
                movementRepository.totalsBetween(startInstant, endExclusive));
    }
}
