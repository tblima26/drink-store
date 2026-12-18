package com.thiago.drink_store.infrastructure.persistence;

import org.bson.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.data.mongodb.core.index.IndexInfo;
import org.springframework.data.mongodb.core.index.IndexOperations;

/**
 * Cria no MongoDB um índice único no nome da bebida que ignora maiúsculas,
 * minúsculas e acentos. É a última barreira contra duplicatas, mesmo com
 * duas requisições chegando ao mesmo tempo.
 */
@Configuration
class DrinkIndexInitializer {

    static final String INDEX_NAME = "uk_drinks_name";

    /** strength 1 (primary) = ignora maiúsculas/minúsculas e acentos. */
    private static final int EXPECTED_STRENGTH = 1;

    private static final Logger log = LoggerFactory.getLogger(DrinkIndexInitializer.class);

    @Bean
    ApplicationRunner createDrinkNameUniqueIndex(MongoTemplate mongoTemplate) {
        return args -> {
            IndexOperations indexOps = mongoTemplate.indexOps(DrinkDocument.class);
            dropIfOutdated(indexOps);

            Index uniqueName = new Index()
                    .on("name", Sort.Direction.ASC)
                    .named(INDEX_NAME)
                    .unique()
                    .collation(MongoDrinkRepository.PT_IGNORE_CASE_AND_ACCENTS);
            try {
                indexOps.createIndex(uniqueName);
            } catch (RuntimeException e) {
                // Normalmente: já existem bebidas duplicadas no banco.
                // A API continua bloqueando novas duplicatas pela regra do DrinkService.
                log.warn("Não foi possível criar o índice único de nome em 'drinks'. "
                        + "Remova as bebidas duplicadas e reinicie a aplicação. Motivo: {}", e.getMessage());
            }
        };
    }

    /** Uma versão anterior criou o índice diferenciando acentos; ele é recriado. */
    private static void dropIfOutdated(IndexOperations indexOps) {
        for (IndexInfo info : indexOps.getIndexInfo()) {
            if (INDEX_NAME.equals(info.getName()) && !hasExpectedStrength(info)) {
                log.info("Recriando o índice {} para também ignorar acentos", INDEX_NAME);
                indexOps.dropIndex(INDEX_NAME);
                return;
            }
        }
    }

    private static boolean hasExpectedStrength(IndexInfo info) {
        Document collation = info.getCollation().orElse(null);
        if (collation == null) {
            return false;
        }
        Number strength = collation.get("strength", Number.class);
        return strength != null && strength.intValue() == EXPECTED_STRENGTH;
    }
}
