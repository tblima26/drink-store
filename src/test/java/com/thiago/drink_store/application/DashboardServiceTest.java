package com.thiago.drink_store.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.thiago.drink_store.domain.model.DashboardSummary;
import com.thiago.drink_store.domain.model.MovementType;
import com.thiago.drink_store.domain.model.StockMovement;

class DashboardServiceTest {

    private static final ZoneId SAO_PAULO = ZoneId.of("America/Sao_Paulo");
    /** 15/12/2026 às 12h em São Paulo. */
    private static final Instant NOW = Instant.parse("2026-12-15T15:00:00Z");

    private InMemoryDrinkRepository drinks;
    private InMemoryStockMovementRepository movements;
    private DashboardService dashboard;

    @BeforeEach
    void setUp() {
        drinks = new InMemoryDrinkRepository();
        movements = new InMemoryStockMovementRepository();
        dashboard = new DashboardService(drinks, movements, Clock.fixed(NOW, ZoneOffset.UTC), SAO_PAULO);
    }

    @Test
    void calculatesInventoryTotals() {
        DrinkService service = new DrinkService(drinks, movements, Clock.fixed(NOW, ZoneOffset.UTC));
        service.create("Coca-Cola", null, new BigDecimal("5.50"), 10); // 55.00
        service.create("Pepsi", null, new BigDecimal("4.00"), 5);      // 20.00
        service.create("Sprite", null, new BigDecimal("3.00"), 0);     //  0.00

        DashboardSummary summary = dashboard.summary(null, null);

        assertEquals(3, summary.inventory().products());
        assertEquals(15, summary.inventory().units());
        assertEquals(new BigDecimal("75.00"), summary.inventory().value());
        assertEquals(1, summary.inventory().outOfStock());
    }

    @Test
    void defaultPeriodIsFromFirstDayOfMonthUntilToday() {
        DashboardSummary summary = dashboard.summary(null, null);

        assertEquals(LocalDate.of(2026, 12, 1), summary.from());
        assertEquals(LocalDate.of(2026, 12, 15), summary.to());
    }

    @Test
    void sumsOnlyMovementsInsideThePeriodUsingLocalDays() {
        // 30/11 às 23h em São Paulo = 01/12 02h UTC: ainda é novembro aqui
        move(MovementType.IN, 100, "2026-12-01T02:00:00Z");
        // 01/12 às 00h30 em São Paulo
        move(MovementType.IN, 40, "2026-12-01T03:30:00Z");
        // 10/12 às 23h59 em São Paulo
        move(MovementType.OUT, 15, "2026-12-11T02:59:00Z");
        // 11/12 em São Paulo: fora do período
        move(MovementType.OUT, 7, "2026-12-11T03:00:00Z");

        DashboardSummary summary = dashboard.summary(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 10));

        assertEquals(40, summary.movements().entries());
        assertEquals(15, summary.movements().exits());
    }

    @Test
    void rejectsInvertedPeriod() {
        assertThrows(IllegalArgumentException.class,
                () -> dashboard.summary(LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 1)));
    }

    private void move(MovementType type, int quantity, String instant) {
        movements.save(StockMovement.create("drink-1", type, quantity, Instant.parse(instant)));
    }
}
