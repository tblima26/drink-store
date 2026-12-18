package com.thiago.drink_store.infrastructure.persistence;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Collation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import com.thiago.drink_store.domain.exception.DrinkAlreadyExistsException;
import com.thiago.drink_store.domain.model.Drink;
import com.thiago.drink_store.domain.model.DrinkFilter;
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
