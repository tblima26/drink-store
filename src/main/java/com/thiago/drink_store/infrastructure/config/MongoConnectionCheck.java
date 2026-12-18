package com.thiago.drink_store.infrastructure.config;

import org.bson.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.core.MongoTemplate;

/** Ao iniciar, confirma que o MongoDB responde (falha cedo se nao houver conexao). */
@Configuration
public class MongoConnectionCheck {

    private static final Logger log = LoggerFactory.getLogger(MongoConnectionCheck.class);

    @Bean
    CommandLineRunner checkMongoConnection(MongoTemplate mongoTemplate) {
        return args -> {
            mongoTemplate.executeCommand(new Document("ping", 1));
            log.info("MongoDB conectado. Banco: {} | Colecoes: {}",
                    mongoTemplate.getDb().getName(), mongoTemplate.getCollectionNames());
        };
    }
}
