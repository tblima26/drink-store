package com.thiago.drink_store.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.thiago.drink_store.domain.exception.DrinkAlreadyExistsException;
import com.thiago.drink_store.domain.exception.DrinkNotFoundException;
import com.thiago.drink_store.domain.model.Drink;
import com.thiago.drink_store.domain.repository.DrinkRepository;

/** Testa os casos de uso sem banco: um repositorio em memoria substitui o MongoDB. */
class DrinkServiceTest {

    private DrinkService service;

    @BeforeEach
    void setUp() {
        service = new DrinkService(new InMemoryDrinkRepository());
    }

    @Test
    void createAssignsIdAndCanBeFound() {
        Drink created = service.create("Guarana", "2L", new BigDecimal("9.90"), 20);

        assertNotNull(created.id());
        assertEquals(created, service.getById(created.id()));
    }

    @Test
    void updateChangesData() {
        Drink created = service.create("Guarana", "2L", new BigDecimal("9.90"), 20);

        Drink updated = service.update(created.id(), "Guarana Zero", "2L", new BigDecimal("10.50"), 15);

        assertEquals("Guarana Zero", service.getById(created.id()).name());
        assertEquals(15, updated.stock());
    }

    @Test
    void deleteRemovesDrink() {
        Drink created = service.create("Guarana", null, BigDecimal.TEN, 1);

        service.delete(created.id());

        assertTrue(service.listAll().isEmpty());
    }

    @Test
    void createRejectsDuplicateNameIgnoringCase() {
        service.create("Red Bull", "Lata 250ml", new BigDecimal("9.90"), 6);

        assertThrows(DrinkAlreadyExistsException.class,
                () -> service.create("  red bull ", "Lata 250ml", new BigDecimal("9.90"), 6));
        assertEquals(1, service.listAll().size());
    }

    @Test
    void updateRejectsNameOfAnotherDrink() {
        service.create("Pepsi", null, BigDecimal.TEN, 1);
        Drink sprite = service.create("Sprite", null, BigDecimal.TEN, 1);

        assertThrows(DrinkAlreadyExistsException.class,
                () -> service.update(sprite.id(), "PEPSI", null, BigDecimal.TEN, 1));
    }

    @Test
    void updateKeepingSameNameIsAllowed() {
        Drink sprite = service.create("Sprite", null, BigDecimal.TEN, 1);

        Drink updated = service.update(sprite.id(), "Sprite", "Lata 350ml", BigDecimal.ONE, 5);

        assertEquals(5, updated.stock());
    }

    @Test
    void missingDrinkThrowsNotFound() {
        assertThrows(DrinkNotFoundException.class, () -> service.getById("nao-existe"));
        assertThrows(DrinkNotFoundException.class, () -> service.delete("nao-existe"));
    }

    private static class InMemoryDrinkRepository implements DrinkRepository {
        private final Map<String, Drink> data = new HashMap<>();

        @Override
        public Drink save(Drink drink) {
            String id = drink.id() != null ? drink.id() : UUID.randomUUID().toString();
            Drink saved = new Drink(id, drink.name(), drink.description(), drink.price(), drink.stock());
            data.put(id, saved);
            return saved;
        }

        @Override
        public Optional<Drink> findById(String id) {
            return Optional.ofNullable(data.get(id));
        }

        @Override
        public List<Drink> findAll() {
            return new ArrayList<>(data.values());
        }

        @Override
        public boolean existsById(String id) {
            return data.containsKey(id);
        }

        @Override
        public void deleteById(String id) {
            data.remove(id);
        }

        @Override
        public boolean existsByName(String name) {
            return data.values().stream().anyMatch(d -> d.name().equalsIgnoreCase(name));
        }

        @Override
        public boolean existsByNameAndIdNot(String name, String id) {
            return data.values().stream()
                    .anyMatch(d -> d.name().equalsIgnoreCase(name) && !d.id().equals(id));
        }
    }
}
