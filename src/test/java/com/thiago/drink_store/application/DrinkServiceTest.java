package com.thiago.drink_store.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.thiago.drink_store.domain.exception.DrinkAlreadyExistsException;
import com.thiago.drink_store.domain.exception.DrinkNotFoundException;
import com.thiago.drink_store.domain.exception.InsufficientStockException;
import com.thiago.drink_store.domain.model.Drink;
import com.thiago.drink_store.domain.model.DrinkFilter;
import com.thiago.drink_store.domain.model.DrinkSortField;
import com.thiago.drink_store.domain.model.MovementType;
import com.thiago.drink_store.domain.model.PageQuery;
import com.thiago.drink_store.domain.model.PageResult;
import com.thiago.drink_store.domain.model.StockMovement;

/** Testa os casos de uso sem banco: repositórios em memória substituem o MongoDB. */
class DrinkServiceTest {

    private static final Instant NOW = Instant.parse("2026-01-01T10:00:00Z");
    private static final PageQuery ALL = new PageQuery(0, 100, DrinkSortField.NAME, true);

    private InMemoryStockMovementRepository movements;
    private DrinkService service;

    @BeforeEach
    void setUp() {
        movements = new InMemoryStockMovementRepository();
        service = new DrinkService(new InMemoryDrinkRepository(), movements, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void createAssignsIdAndTimestamps() {
        Drink created = service.create("Guaraná", "2L", new BigDecimal("9.90"), 20);

        assertNotNull(created.id());
        assertEquals(NOW, created.createdAt());
        assertEquals(created, service.getById(created.id()));
    }

    @Test
    void createRecordsInitialStockAsEntry() {
        Drink created = service.create("Guaraná", "2L", new BigDecimal("9.90"), 20);

        assertEquals(1, movements.saved.size());
        StockMovement entry = movements.saved.get(0);
        assertEquals(created.id(), entry.drinkId());
        assertEquals(MovementType.IN, entry.type());
        assertEquals(20, entry.quantity());
    }

    @Test
    void createWithZeroStockRecordsNoMovement() {
        service.create("Guaraná", "2L", new BigDecimal("9.90"), 0);

        assertTrue(movements.saved.isEmpty());
    }

    @Test
    void updateChangesDataButKeepsStock() {
        Drink created = service.create("Guaraná", "2L", new BigDecimal("9.90"), 20);

        Drink updated = service.update(created.id(), "Guaraná Zero", "2L", new BigDecimal("10.50"));

        assertEquals("Guaraná Zero", service.getById(created.id()).name());
        assertEquals(new BigDecimal("10.50"), updated.price());
        assertEquals(20, updated.stock());
    }

    @Test
    void deleteRemovesDrink() {
        Drink created = service.create("Guaraná", null, BigDecimal.TEN, 1);

        service.delete(created.id());

        assertEquals(0, service.search(DrinkFilter.NONE, ALL).totalElements());
    }

    @Test
    void missingDrinkThrowsNotFound() {
        assertThrows(DrinkNotFoundException.class, () -> service.getById("nao-existe"));
        assertThrows(DrinkNotFoundException.class, () -> service.delete("nao-existe"));
        assertThrows(DrinkNotFoundException.class,
                () -> service.update("nao-existe", "X", null, BigDecimal.ONE));
        assertThrows(DrinkNotFoundException.class,
                () -> service.moveStock("nao-existe", MovementType.IN, 1));
    }

    @Test
    void createRejectsDuplicateNameIgnoringCaseAndAccents() {
        service.create("Guaraná", "Lata 350ml", new BigDecimal("4.50"), 6);

        assertThrows(DrinkAlreadyExistsException.class,
                () -> service.create("  GUARANA ", "Lata 350ml", new BigDecimal("4.50"), 6));
        assertEquals(1, service.search(DrinkFilter.NONE, ALL).totalElements());
    }

    @Test
    void updateRejectsNameOfAnotherDrink() {
        service.create("Pepsi", null, BigDecimal.TEN, 1);
        Drink sprite = service.create("Sprite", null, BigDecimal.TEN, 1);

        assertThrows(DrinkAlreadyExistsException.class,
                () -> service.update(sprite.id(), "PEPSI", null, BigDecimal.TEN));
    }

    @Test
    void updateKeepingSameNameIsAllowed() {
        Drink sprite = service.create("Sprite", null, BigDecimal.TEN, 1);

        Drink updated = service.update(sprite.id(), "Sprite", "Lata 350ml", BigDecimal.ONE);

        assertEquals("Lata 350ml", updated.description());
    }

    @Test
    void searchDelegatesFilterAndPaging() {
        service.create("Coca-Cola", null, new BigDecimal("5.50"), 10);
        service.create("Coca-Cola Zero", null, new BigDecimal("5.90"), 0);
        service.create("Pepsi", null, new BigDecimal("4.50"), 12);

        PageResult<Drink> result = service.search(new DrinkFilter("coca", null, null, true), ALL);

        assertEquals(1, result.totalElements());
        assertEquals("Coca-Cola", result.content().get(0).name());
    }

    // ---------- Entradas e saídas ----------

    @Test
    void entryIncreasesStockAndIsRecorded() {
        Drink drink = service.create("Pepsi", null, BigDecimal.TEN, 10);

        Drink after = service.moveStock(drink.id(), MovementType.IN, 24);

        assertEquals(34, after.stock());
        assertEquals(2, movements.saved.size()); // estoque inicial + esta entrada
        assertEquals(24, movements.saved.get(1).quantity());
    }

    @Test
    void exitDecreasesStock() {
        Drink drink = service.create("Pepsi", null, BigDecimal.TEN, 10);

        Drink after = service.moveStock(drink.id(), MovementType.OUT, 10);

        assertEquals(0, after.stock());
    }

    @Test
    void exitGreaterThanStockIsRejectedAndChangesNothing() {
        Drink drink = service.create("Pepsi", null, BigDecimal.TEN, 10);

        InsufficientStockException ex = assertThrows(InsufficientStockException.class,
                () -> service.moveStock(drink.id(), MovementType.OUT, 11));

        assertTrue(ex.getMessage().contains("disponível 10"));
        assertEquals(10, service.getById(drink.id()).stock());
        assertEquals(1, movements.saved.size()); // só o estoque inicial
    }

    @Test
    void movementRejectsZeroOrNegativeQuantity() {
        Drink drink = service.create("Pepsi", null, BigDecimal.TEN, 10);

        assertThrows(IllegalArgumentException.class, () -> service.moveStock(drink.id(), MovementType.IN, 0));
        assertThrows(IllegalArgumentException.class, () -> service.moveStock(drink.id(), MovementType.OUT, -5));
        assertEquals(10, service.getById(drink.id()).stock());
    }

    @Test
    void inMemoryRepositoryHelperSanityCheck() {
        assertTrue(InMemoryDrinkRepository.sameName("Guaraná", "guarana"));
    }
}
