package com.thiago.drink_store.application;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import com.thiago.drink_store.domain.model.Drink;
import com.thiago.drink_store.domain.model.DrinkFilter;
import com.thiago.drink_store.domain.model.InventoryTotals;
import com.thiago.drink_store.domain.model.PageQuery;
import com.thiago.drink_store.domain.model.PageResult;
import com.thiago.drink_store.domain.repository.DrinkRepository;

/** Repositório em memória que imita as regras do MongoDB usadas pela aplicação. */
class InMemoryDrinkRepository implements DrinkRepository {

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
    public Optional<Drink> update(Drink drink) {
        Drink current = data.get(drink.id());
        if (current == null) {
            return Optional.empty();
        }
        // como no MongoDB: não mexe no estoque
        Drink saved = new Drink(current.id(), drink.name(), drink.description(), drink.price(),
                current.stock(), current.createdAt(), drink.updatedAt());
        data.put(saved.id(), saved);
        return Optional.of(saved);
    }

    @Override
    public Optional<Drink> changeStock(String id, int delta, Instant now) {
        Drink current = data.get(id);
        if (current == null || current.stock() + delta < 0) {
            return Optional.empty();
        }
        Drink saved = new Drink(current.id(), current.name(), current.description(), current.price(),
                current.stock() + delta, current.createdAt(), now);
        data.put(id, saved);
        return Optional.of(saved);
    }

    @Override
    public InventoryTotals inventoryTotals() {
        long units = data.values().stream().mapToLong(Drink::stock).sum();
        BigDecimal value = data.values().stream()
                .map(d -> d.price().multiply(BigDecimal.valueOf(d.stock())))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2);
        long outOfStock = data.values().stream().filter(d -> d.stock() == 0).count();
        return new InventoryTotals(data.size(), units, value, outOfStock);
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

    static boolean sameName(String a, String b) {
        return normalize(a).equals(normalize(b));
    }

    private static String normalize(String s) {
        return Normalizer.normalize(s.trim(), Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase();
    }
}
