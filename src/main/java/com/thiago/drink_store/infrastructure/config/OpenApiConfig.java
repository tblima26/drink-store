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

    public static final String BEARER_AUTH = "bearerAuth";

    @Bean
    OpenAPI drinkStoreOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Drink Store API")
                        .version("1.0")
                        .description("API REST para gerenciar o catálogo de uma loja de bebidas. "
                                + "Consultas são públicas; cadastrar, editar e excluir exigem um token JWT. "
                                + "Faça login em POST /api/auth/login com ADMIN_USERNAME e ADMIN_PASSWORD do .env, "
                                + "copie o accessToken e cole no botão Authorize."))
                .components(new Components().addSecuritySchemes(BEARER_AUTH,
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")));
    }
}
