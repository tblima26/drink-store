package com.thiago.drink_store.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import com.thiago.drink_store.domain.model.Drink;

class DrinkTest {

    @Test
    void createsValidDrink() {
        Drink drink = Drink.create("  Coca-Cola  ", "Lata 350ml", new BigDecimal("5.50"), 10);

        assertEquals("Coca-Cola", drink.name());
        assertEquals(new BigDecimal("5.50"), drink.price());
    }

    @Test
    void rejectsBlankName() {
        assertThrows(IllegalArgumentException.class,
                () -> Drink.create(" ", null, BigDecimal.ONE, 1));
    }

    @Test
    void rejectsNegativePrice() {
        assertThrows(IllegalArgumentException.class,
                () -> Drink.create("Agua", null, new BigDecimal("-1"), 1));
    }

    @Test
    void rejectsNegativeStock() {
        assertThrows(IllegalArgumentException.class,
                () -> Drink.create("Agua", null, BigDecimal.ONE, -1));
    }

    @Test
    void updateKeepsId() {
        Drink drink = new Drink("abc", "Suco", null, BigDecimal.TEN, 5);

        Drink updated = drink.update("Suco de Uva", "1L", new BigDecimal("12.00"), 3);

        assertEquals("abc", updated.id());
        assertEquals("Suco de Uva", updated.name());
    }
}
