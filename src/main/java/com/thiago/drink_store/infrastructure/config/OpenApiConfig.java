package com.thiago.drink_store.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;

/** Documentação OpenAPI exibida no Swagger UI (/swagger-ui.html). */
@Configuration
public class OpenApiConfig {

    public static final String BASIC_AUTH = "basicAuth";

    @Bean
    OpenAPI drinkStoreOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Drink Store API")
                        .version("1.0")
                        .description("API REST para gerenciar o catálogo de uma loja de bebidas. "
                                + "Consultas são públicas; cadastrar, editar e excluir exigem login "
                                + "(botão Authorize, com ADMIN_USERNAME e ADMIN_PASSWORD do .env)."))
                .components(new Components().addSecuritySchemes(BASIC_AUTH,
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("basic")));
    }
}
