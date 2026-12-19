package com.thiago.drink_store.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.Instant;

import org.junit.jupiter.api.Test;

import com.thiago.drink_store.domain.model.Drink;
import com.thiago.drink_store.domain.model.DrinkFilter;
import com.thiago.drink_store.domain.model.DrinkSortField;
import com.thiago.drink_store.domain.model.MovementType;
import com.thiago.drink_store.domain.model.PageQuery;
import com.thiago.drink_store.domain.model.PageResult;
import com.thiago.drink_store.domain.model.StockMovement;

import java.util.List;

class DrinkTest {

    private static final Instant T1 = Instant.parse("2026-01-01T10:00:00Z");
    private static final Instant T2 = Instant.parse("2026-01-02T10:00:00Z");

    @Test
    void createsValidDrinkWithTimestamps() {
        Drink drink = Drink.create("  Coca-Cola  ", "Lata 350ml", new BigDecimal("5.50"), 10, T1);

        assertEquals("Coca-Cola", drink.name());
        assertEquals(new BigDecimal("5.50"), drink.price());
        assertNull(drink.id());
        assertEquals(T1, drink.createdAt());
        assertEquals(T1, drink.updatedAt());
    }

    @Test
    void rejectsBlankName() {
        assertThrows(IllegalArgumentException.class,
                () -> Drink.create(" ", null, BigDecimal.ONE, 1, T1));
    }

    @Test
    void rejectsNegativePrice() {
        assertThrows(IllegalArgumentException.class,
                () -> Drink.create("Água", null, new BigDecimal("-1"), 1, T1));
    }

    @Test
    void rejectsNegativeStock() {
        assertThrows(IllegalArgumentException.class,
                () -> Drink.create("Água", null, BigDecimal.ONE, -1, T1));
    }

    @Test
    void updateKeepsIdStockAndCreatedAtAndChangesUpdatedAt() {
        Drink drink = new Drink("abc", "Suco", null, BigDecimal.TEN, 5, T1, T1);

        Drink updated = drink.update("Suco de Uva", "1L", new BigDecimal("12.00"), T2);

        assertEquals("abc", updated.id());
        assertEquals("Suco de Uva", updated.name());
        assertEquals(5, updated.stock());
        assertEquals(T1, updated.createdAt());
        assertEquals(T2, updated.updatedAt());
    }

    @Test
    void movementDeltaIsPositiveForEntryAndNegativeForExit() {
        assertEquals(24, StockMovement.create("d1", MovementType.IN, 24, T1).stockDelta());
        assertEquals(-6, StockMovement.create("d1", MovementType.OUT, 6, T1).stockDelta());
    }

    @Test
    void movementRejectsInvalidData() {
        assertThrows(IllegalArgumentException.class, () -> StockMovement.create("d1", MovementType.IN, 0, T1));
        assertThrows(IllegalArgumentException.class, () -> StockMovement.create("d1", null, 1, T1));
        assertThrows(IllegalArgumentException.class, () -> StockMovement.create(" ", MovementType.IN, 1, T1));
    }

    @Test
    void filterRejectsMinPriceGreaterThanMaxPrice() {
        assertThrows(IllegalArgumentException.class,
                () -> new DrinkFilter(null, new BigDecimal("10"), new BigDecimal("5"), null));
    }

    @Test
    void filterTreatsBlankNameAsNoFilter() {
        assertNull(new DrinkFilter("  ", null, null, null).name());
    }

    @Test
    void pageQueryValidatesLimits() {
        assertThrows(IllegalArgumentException.class, () -> new PageQuery(-1, 20, DrinkSortField.NAME, true));
        assertThrows(IllegalArgumentException.class, () -> new PageQuery(0, 0, DrinkSortField.NAME, true));
        assertThrows(IllegalArgumentException.class, () -> new PageQuery(0, 101, DrinkSortField.NAME, true));
    }

    @Test
    void sortFieldRejectsUnknownValue() {
        assertEquals(DrinkSortField.PRICE, DrinkSortField.fromApiName("PRICE"));
        assertThrows(IllegalArgumentException.class, () -> DrinkSortField.fromApiName("senha"));
    }

    @Test
    void pageResultCalculatesTotalPages() {
        assertEquals(3, new PageResult<>(List.of(), 0, 20, 41).totalPages());
        assertEquals(0, new PageResult<>(List.of(), 0, 20, 0).totalPages());
    }
}
