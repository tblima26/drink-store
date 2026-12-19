package com.thiago.drink_store.infrastructure.persistence;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

import org.bson.Document;
import org.bson.types.Decimal128;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Collation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Repository;

import com.thiago.drink_store.domain.exception.DrinkAlreadyExistsException;
import com.thiago.drink_store.domain.model.Drink;
import com.thiago.drink_store.domain.model.DrinkFilter;
import com.thiago.drink_store.domain.model.InventoryTotals;
import com.thiago.drink_store.domain.model.PageQuery;
import com.thiago.drink_store.domain.model.PageResult;
import com.thiago.drink_store.domain.repository.DrinkRepository;

/** Adaptador: implementa a porta do domínio usando MongoDB. */
@Repository
public class MongoDrinkRepository implements DrinkRepository {

    /**
     * Comparação em português que ignora maiúsculas/minúsculas E acentos
     * ("guarana" = "Guaraná"). É a mesma do índice único de nome.
     */
    static final Collation PT_IGNORE_CASE_AND_ACCENTS =
            Collation.of("pt").strength(Collation.ComparisonLevel.primary());

    private final SpringDataDrinkRepository springData;
    private final MongoTemplate mongoTemplate;

    MongoDrinkRepository(SpringDataDrinkRepository springData, MongoTemplate mongoTemplate) {
        this.springData = springData;
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public Drink save(Drink drink) {
        try {
            return DrinkDocument.toDomain(springData.save(DrinkDocument.fromDomain(drink)));
        } catch (DuplicateKeyException e) {
            // O índice único do Mongo barrou (ex.: dois cadastros iguais ao mesmo tempo)
            throw new DrinkAlreadyExistsException(drink.name());
        }
    }

    /** Grava só os campos editáveis; o estoque fica como está no banco. */
    @Override
    public Optional<Drink> update(Drink drink) {
        Update update = new Update()
                .set("name", drink.name())
                .set("description", drink.description())
                .set("price", drink.price())
                .set("updatedAt", drink.updatedAt());
        try {
            return Optional.ofNullable(mongoTemplate.findAndModify(byId(drink.id()), update,
                    FindAndModifyOptions.options().returnNew(true), DrinkDocument.class))
                    .map(DrinkDocument::toDomain);
        } catch (DuplicateKeyException e) {
            throw new DrinkAlreadyExistsException(drink.name());
        }
    }

    /**
     * Um único comando no MongoDB: "se a bebida existe (e, na saída, tem estoque
     * suficiente), some delta ao estoque". Como o Mongo faz isso de forma atômica,
     * duas saídas ao mesmo tempo nunca deixam o estoque negativo.
     */
    @Override
    public Optional<Drink> changeStock(String id, int delta, Instant now) {
        Query query = byId(id);
        if (delta < 0) {
            query.addCriteria(Criteria.where("stock").gte(-delta));
        }
        Update update = new Update().inc("stock", delta).set("updatedAt", now);
        return Optional.ofNullable(mongoTemplate.findAndModify(query, update,
                FindAndModifyOptions.options().returnNew(true), DrinkDocument.class))
                .map(DrinkDocument::toDomain);
    }

    /** Uma única agregação calcula todos os totais dentro do próprio MongoDB. */
    @Override
    public InventoryTotals inventoryTotals() {
        Document group = new Document("$group", new Document("_id", null)
                .append("products", new Document("$sum", 1))
                .append("units", new Document("$sum", "$stock"))
                .append("value", new Document("$sum", new Document("$multiply", List.of("$price", "$stock"))))
                .append("outOfStock", new Document("$sum",
                        new Document("$cond", List.of(new Document("$eq", List.of("$stock", 0)), 1, 0)))));

        Document result = mongoTemplate.getCollection(mongoTemplate.getCollectionName(DrinkDocument.class))
                .aggregate(List.of(group))
                .first();
        if (result == null) {
            return InventoryTotals.EMPTY; // nenhuma bebida cadastrada
        }
        return new InventoryTotals(
                ((Number) result.get("products")).longValue(),
                ((Number) result.get("units")).longValue(),
                toBigDecimal(result.get("value")).setScale(2, RoundingMode.HALF_UP),
                ((Number) result.get("outOfStock")).longValue());
    }

    @Override
    public Optional<Drink> findById(String id) {
        return springData.findById(id).map(DrinkDocument::toDomain);
    }

    @Override
    public PageResult<Drink> search(DrinkFilter filter, PageQuery pageQuery) {
        Query query = new Query(toCriteria(filter)).collation(PT_IGNORE_CASE_AND_ACCENTS);
        long total = mongoTemplate.count(query, DrinkDocument.class);

        Sort.Direction direction = pageQuery.ascending() ? Sort.Direction.ASC : Sort.Direction.DESC;
        query.with(Sort.by(direction, pageQuery.sortBy().apiName()).and(Sort.by("_id")))
                .skip((long) pageQuery.page() * pageQuery.size())
                .limit(pageQuery.size());

        List<Drink> content = mongoTemplate.find(query, DrinkDocument.class).stream()
                .map(DrinkDocument::toDomain)
                .toList();
        return new PageResult<>(content, pageQuery.page(), pageQuery.size(), total);
    }

    @Override
    public boolean existsById(String id) {
        return springData.existsById(id);
    }

    @Override
    public void deleteById(String id) {
        springData.deleteById(id);
    }

    @Override
    public boolean existsByName(String name) {
        return mongoTemplate.exists(nameQuery(name), DrinkDocument.class);
    }

    @Override
    public boolean existsByNameAndIdNot(String name, String id) {
        Query query = nameQuery(name).addCriteria(Criteria.where("id").ne(id));
        return mongoTemplate.exists(query, DrinkDocument.class);
    }

    private static Query byId(String id) {
        return Query.query(Criteria.where("id").is(id));
    }

    private static BigDecimal toBigDecimal(Object value) {
        if (value instanceof Decimal128 decimal) {
            return decimal.bigDecimalValue();
        }
        return new BigDecimal(value.toString());
    }

    private static Query nameQuery(String name) {
        return Query.query(Criteria.where("name").is(name)).collation(PT_IGNORE_CASE_AND_ACCENTS);
    }

    private static Criteria toCriteria(DrinkFilter filter) {
        List<Criteria> criteria = new ArrayList<>();
        if (filter.name() != null) {
            // "contém", sem diferenciar maiúsculas/minúsculas; Pattern.quote evita injeção de regex
            criteria.add(Criteria.where("name").regex(Pattern.quote(filter.name().trim()), "i"));
        }
        if (filter.minPrice() != null) {
            criteria.add(Criteria.where("price").gte(filter.minPrice()));
        }
        if (filter.maxPrice() != null) {
            criteria.add(Criteria.where("price").lte(filter.maxPrice()));
        }
        if (filter.inStock() != null) {
            criteria.add(filter.inStock()
                    ? Criteria.where("stock").gt(0)
                    : Criteria.where("stock").is(0));
        }
        return criteria.isEmpty() ? new Criteria() : new Criteria().andOperator(criteria);
    }
}
