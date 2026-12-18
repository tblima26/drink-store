package com.thiago.drink_store.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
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
import com.thiago.drink_store.domain.model.DrinkFilter;
import com.thiago.drink_store.domain.model.DrinkSortField;
import com.thiago.drink_store.domain.model.PageQuery;
import com.thiago.drink_store.domain.model.PageResult;
import com.thiago.drink_store.domain.repository.DrinkRepository;

/** Testa os casos de uso sem banco: um repositório em memória substitui o MongoDB. */
class DrinkServiceTest {

    private static final Instant NOW = Instant.parse("2026-01-01T10:00:00Z");
    private static final PageQuery ALL = new PageQuery(0, 100, DrinkSortField.NAME, true);

    private DrinkService service;

    @BeforeEach
    void setUp() {
        service = new DrinkService(new InMemoryDrinkRepository(), Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void createAssignsIdAndTimestamps() {
        Drink created = service.create("Guaraná", "2L", new BigDecimal("9.90"), 20);

        assertNotNull(created.id());
        assertEquals(NOW, created.createdAt());
        assertEquals(created, service.getById(created.id()));
    }

    @Test
    void updateChangesData() {
        Drink created = service.create("Guaraná", "2L", new BigDecimal("9.90"), 20);

        Drink updated = service.update(created.id(), "Guaraná Zero", "2L", new BigDecimal("10.50"), 15);

        assertEquals("Guaraná Zero", service.getById(created.id()).name());
        assertEquals(15, updated.stock());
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
                () -> service.update("nao-existe", "X", null, BigDecimal.ONE, 1));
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
                () -> service.update(sprite.id(), "PEPSI", null, BigDecimal.TEN, 1));
    }

    @Test
    void updateKeepingSameNameIsAllowed() {
        Drink sprite = service.create("Sprite", null, BigDecimal.TEN, 1);

        Drink updated = service.update(sprite.id(), "Sprite", "Lata 350ml", BigDecimal.ONE, 5);

        assertEquals(5, updated.stock());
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

    /** Repositório em memória que imita as regras do MongoDB usadas pela aplicação. */
    private static class InMemoryDrinkRepository implements DrinkRepository {
        private final Map<String, Drink> data = new HashMap<>();

        @Override
        public Drink save(Drink drink) {
            String id = drink.id() != null ? drink.id() : UUID.randomUUID().toString();
            Drink saved = new Drink(id, drink.name(), drink.description(), drink.price(),
                    drink.stock(), drink.createdAt(), drink.updatedAt());
            data.put(id, saved);
            return saved;
        }

        @Override
        public Optional<Drink> findById(String id) {
            return Optional.ofNullable(data.get(id));
        }

        @Override
        public PageResult<Drink> search(DrinkFilter filter, PageQuery pageQuery) {
            List<Drink> matches = data.values().stream()
                    .filter(d -> filter.name() == null || d.name().toLowerCase().contains(filter.name().toLowerCase()))
                    .filter(d -> filter.minPrice() == null || d.price().compareTo(filter.minPrice()) >= 0)
                    .filter(d -> filter.maxPrice() == null || d.price().compareTo(filter.maxPrice()) <= 0)
                    .filter(d -> filter.inStock() == null || (d.stock() > 0) == filter.inStock())
                    .sorted((a, b) -> a.name().compareToIgnoreCase(b.name()))
                    .toList();
            int from = Math.min(pageQuery.page() * pageQuery.size(), matches.size());
            int to = Math.min(from + pageQuery.size(), matches.size());
            return new PageResult<>(matches.subList(from, to), pageQuery.page(), pageQuery.size(), matches.size());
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
            return data.values().stream().anyMatch(d -> sameName(d.name(), name));
        }

        @Override
        public boolean existsByNameAndIdNot(String name, String id) {
            return data.values().stream().anyMatch(d -> sameName(d.name(), name) && !d.id().equals(id));
        }

        private static boolean sameName(String a, String b) {
            return normalize(a).equals(normalize(b));
        }

        private static String normalize(String s) {
            return Normalizer.normalize(s.trim(), Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase();
        }
    }

    @Test
    void inMemoryRepositoryHelperSanityCheck() {
        assertTrue(InMemoryDrinkRepository.sameName("Guaraná", "guarana"));
    }
}
