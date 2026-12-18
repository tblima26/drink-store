package com.thiago.drink_store.infrastructure.persistence;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.data.mongodb.core.query.Collation;

/**
 * Cria no MongoDB um indice unico no nome da bebida, sem diferenciar
 * maiusculas de minusculas. E a ultima barreira contra duplicatas,
 * mesmo com duas requisicoes chegando ao mesmo tempo.
 */
@Configuration
class DrinkIndexInitializer {

    private static final Logger log = LoggerFactory.getLogger(DrinkIndexInitializer.class);

    @Bean
    ApplicationRunner createDrinkNameUniqueIndex(MongoTemplate mongoTemplate) {
        return args -> {
            Index uniqueName = new Index()
                    .on("name", Sort.Direction.ASC)
                    .named("uk_drinks_name")
                    .unique()
                    .collation(Collation.of("pt").strength(Collation.ComparisonLevel.secondary()));
            try {
                mongoTemplate.indexOps(DrinkDocument.class).createIndex(uniqueName);
            } catch (RuntimeException e) {
                // Normalmente: ja existem bebidas duplicadas no banco.
                // A API continua bloqueando novas duplicatas pela regra do DrinkService.
                log.warn("Nao foi possivel criar o indice unico de nome em 'drinks'. "
                        + "Remova as bebidas duplicadas e reinicie a aplicacao. Motivo: {}", e.getMessage());
            }
        };
    }
}
