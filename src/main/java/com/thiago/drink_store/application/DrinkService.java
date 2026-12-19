package com.thiago.drink_store.application;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

import com.thiago.drink_store.domain.exception.DrinkAlreadyExistsException;
import com.thiago.drink_store.domain.exception.DrinkNotFoundException;
import com.thiago.drink_store.domain.exception.InsufficientStockException;
import com.thiago.drink_store.domain.model.Drink;
import com.thiago.drink_store.domain.model.DrinkFilter;
import com.thiago.drink_store.domain.model.MovementType;
import com.thiago.drink_store.domain.model.PageQuery;
import com.thiago.drink_store.domain.model.PageResult;
import com.thiago.drink_store.domain.model.StockMovement;
import com.thiago.drink_store.domain.repository.DrinkRepository;
import com.thiago.drink_store.domain.repository.StockMovementRepository;

/**
 * Casos de uso de bebidas. Orquestra o domínio usando apenas as interfaces
 * de repositório; não conhece Spring, HTTP nem MongoDB.
 * O Spring cria esta classe em infrastructure.config.UseCaseConfig.
 */
public class DrinkService {

    private final DrinkRepository repository;
    private final StockMovementRepository movementRepository;
    private final Clock clock;

    public DrinkService(DrinkRepository repository, StockMovementRepository movementRepository, Clock clock) {
        this.repository = repository;
        this.movementRepository = movementRepository;
        this.clock = clock;
    }

    /** Cadastra a bebida. O estoque inicial é registrado como uma entrada (IN). */
    public Drink create(String name, String description, BigDecimal price, int stock) {
        Instant now = now();
        Drink drink = Drink.create(name, description, price, stock, now);
        if (repository.existsByName(drink.name())) {
            throw new DrinkAlreadyExistsException(drink.name());
        }
        Drink saved = repository.save(drink);
        if (stock > 0) {
            movementRepository.save(StockMovement.create(saved.id(), MovementType.IN, stock, now));
        }
        return saved;
    }

    public PageResult<Drink> search(DrinkFilter filter, PageQuery pageQuery) {
        return repository.search(filter, pageQuery);
    }

    public Drink getById(String id) {
        return repository.findById(id).orElseThrow(() -> new DrinkNotFoundException(id));
    }

    /** Altera nome, descrição e preço. O estoque só muda por {@link #moveStock}. */
    public Drink update(String id, String name, String description, BigDecimal price) {
        Drink updated = getById(id).update(name, description, price, now());
        if (repository.existsByNameAndIdNot(updated.name(), id)) {
            throw new DrinkAlreadyExistsException(updated.name());
        }
        return repository.update(updated).orElseThrow(() -> new DrinkNotFoundException(id));
    }

    public void delete(String id) {
        if (!repository.existsById(id)) {
            throw new DrinkNotFoundException(id);
        }
        repository.deleteById(id);
    }

    /**
     * Registra uma entrada ou saída e atualiza o estoque.
     * A saída é recusada se não houver estoque suficiente.
     */
    public Drink moveStock(String id, MovementType type, int quantity) {
        Instant now = now();
        StockMovement movement = StockMovement.create(id, type, quantity, now); // valida tipo e quantidade

        Drink drink = repository.changeStock(id, movement.stockDelta(), now)
                .orElseThrow(() -> {
                    // não alterou: ou a bebida não existe, ou faltou estoque
                    Drink current = getById(id);
                    return new InsufficientStockException(current.name(), current.stock(), quantity);
                });
        movementRepository.save(movement);
        return drink;
    }

    /** O MongoDB guarda datas com precisão de milissegundos. */
    private Instant now() {
        return Instant.now(clock).truncatedTo(ChronoUnit.MILLIS);
    }
}
