package com.thiago.drink_store.web;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.testcontainers.junit.jupiter.Testcontainers;

import com.thiago.drink_store.TestcontainersConfiguration;
import com.thiago.drink_store.infrastructure.persistence.DrinkDocument;

/**
 * Testa a API de ponta a ponta (HTTP -> controller -> service -> MongoDB real no Docker).
 * Pulado automaticamente se o Docker não estiver rodando.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
@Testcontainers(disabledWithoutDocker = true)
class DrinkApiIntegrationTest {

    private static final RequestPostProcessor ADMIN = httpBasic("admin-teste", "senha-teste");

    @Autowired
    private MockMvc mvc;

    @Autowired
    private MongoTemplate mongoTemplate;

    @BeforeEach
    void cleanDatabase() {
        // remove os documentos, mas mantém a coleção e o índice único
        mongoTemplate.remove(new Query(), DrinkDocument.class);
    }

    // ---------- CRUD ----------

    @Test
    void createsAndFetchesDrinkWithTimestamps() throws Exception {
        String id = createDrink("Coca-Cola", "5.50", 10);

        mvc.perform(get("/api/drinks/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Coca-Cola"))
                .andExpect(jsonPath("$.price").value(5.50))
                .andExpect(jsonPath("$.createdAt", notNullValue()))
                .andExpect(jsonPath("$.updatedAt", notNullValue()));
    }

    @Test
    void updatesDrink() throws Exception {
        String id = createDrink("Coca-Cola", "5.50", 10);

        mvc.perform(json(put("/api/drinks/" + id), drinkJson("Coca-Cola Zero", "5.90", 8)).with(ADMIN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Coca-Cola Zero"))
                .andExpect(jsonPath("$.stock").value(8));
    }

    @Test
    void deletesDrink() throws Exception {
        String id = createDrink("Coca-Cola", "5.50", 10);

        mvc.perform(delete("/api/drinks/" + id).with(ADMIN)).andExpect(status().isNoContent());
        mvc.perform(get("/api/drinks/" + id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail", containsString("Bebida não encontrada")));
    }

    // ---------- Segurança ----------

    @Test
    void writeWithoutLoginReturns401() throws Exception {
        mvc.perform(json(post("/api/drinks"), drinkJson("Pepsi", "4.50", 1)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void writeWithWrongPasswordReturns401() throws Exception {
        mvc.perform(json(post("/api/drinks"), drinkJson("Pepsi", "4.50", 1)).with(httpBasic("admin-teste", "errada")))
                .andExpect(status().isUnauthorized());
    }

    // ---------- Item 1: mensagens de validação ----------

    @Test
    void invalidBodyListsEachFieldError() throws Exception {
        mvc.perform(json(post("/api/drinks"), "{\"name\":\"\",\"price\":-1}").with(ADMIN))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Um ou mais campos estão inválidos"))
                .andExpect(jsonPath("$.errors", hasSize(3)))
                .andExpect(jsonPath("$.errors[0].field").value("name"))
                .andExpect(jsonPath("$.errors[0].message").value("é obrigatório"))
                .andExpect(jsonPath("$.errors[1].field").value("price"))
                .andExpect(jsonPath("$.errors[1].message").value("deve ser maior ou igual a 0"))
                .andExpect(jsonPath("$.errors[2].field").value("stock"));
    }

    @Test
    void malformedJsonReturnsClearMessage() throws Exception {
        mvc.perform(json(post("/api/drinks"), "{ isto nao e json").with(ADMIN))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail", containsString("não é um JSON válido")));
    }

    // ---------- Itens 2 e 3: paginação, filtros e ordenação ----------

    @Test
    void paginatesResults() throws Exception {
        for (int i = 1; i <= 5; i++) {
            createDrink("Bebida " + i, "1.00", 1);
        }

        mvc.perform(get("/api/drinks").param("page", "1").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.content[0].name").value("Bebida 3"))
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.totalElements").value(5))
                .andExpect(jsonPath("$.totalPages").value(3));
    }

    @Test
    void filtersByNamePriceAndStock() throws Exception {
        createDrink("Coca-Cola", "5.50", 10);
        createDrink("Coca-Cola Zero", "5.90", 0);
        createDrink("Pepsi", "4.50", 12);
        createDrink("Red Bull", "9.90", 6);

        mvc.perform(get("/api/drinks").param("name", "COCA"))
                .andExpect(jsonPath("$.totalElements").value(2));

        mvc.perform(get("/api/drinks").param("minPrice", "5").param("maxPrice", "6"))
                .andExpect(jsonPath("$.totalElements").value(2));

        mvc.perform(get("/api/drinks").param("inStock", "false"))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].name").value("Coca-Cola Zero"));

        mvc.perform(get("/api/drinks").param("name", "coca").param("inStock", "true"))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].name").value("Coca-Cola"));
    }

    @Test
    void sortsByPriceDescending() throws Exception {
        createDrink("Pepsi", "4.50", 1);
        createDrink("Red Bull", "9.90", 1);
        createDrink("Coca-Cola", "5.50", 1);

        mvc.perform(get("/api/drinks").param("sort", "price").param("direction", "desc"))
                .andExpect(jsonPath("$.content[0].name").value("Red Bull"))
                .andExpect(jsonPath("$.content[1].name").value("Coca-Cola"))
                .andExpect(jsonPath("$.content[2].name").value("Pepsi"));
    }

    @Test
    void sortsNamesAlphabeticallyIgnoringAccentsAndCase() throws Exception {
        createDrink("Suco", "1.00", 1);
        createDrink("Água Mineral", "1.00", 1);
        createDrink("energético", "1.00", 1);

        mvc.perform(get("/api/drinks"))
                .andExpect(jsonPath("$.content[0].name").value("Água Mineral"))
                .andExpect(jsonPath("$.content[1].name").value("energético"))
                .andExpect(jsonPath("$.content[2].name").value("Suco"));
    }

    @Test
    void invalidListParametersReturn400() throws Exception {
        mvc.perform(get("/api/drinks").param("sort", "senha"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail", containsString("Ordenação inválida")));
        mvc.perform(get("/api/drinks").param("size", "500"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/drinks").param("minPrice", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail", containsString("minPrice")));
        mvc.perform(get("/api/drinks").param("minPrice", "10").param("maxPrice", "5"))
                .andExpect(status().isBadRequest());
    }

    // ---------- Item 8: duplicidade ignorando acentos ----------

    @Test
    void rejectsDuplicateNameIgnoringCaseAndAccents() throws Exception {
        createDrink("Guaraná Antarctica", "4.50", 15);

        mvc.perform(json(post("/api/drinks"), drinkJson("GUARANA antarctica", "4.50", 15)).with(ADMIN))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail", containsString("Já existe")));
    }

    @Test
    void rejectsRenamingToAnotherDrinksName() throws Exception {
        createDrink("Pepsi", "4.50", 1);
        String spriteId = createDrink("Sprite", "4.50", 1);

        mvc.perform(json(put("/api/drinks/" + spriteId), drinkJson("pépsi", "4.50", 1)).with(ADMIN))
                .andExpect(status().isConflict());
    }

    // ---------- Item 4: Swagger ----------

    @Test
    void exposesOpenApiDocumentation() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("Drink Store API"))
                .andExpect(jsonPath("$.paths['/api/drinks']", notNullValue()));
    }

    // ---------- Auxiliares ----------

    private String createDrink(String name, String price, int stock) throws Exception {
        String body = mvc.perform(json(post("/api/drinks"), drinkJson(name, price, stock)).with(ADMIN))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return com.jayway.jsonpath.JsonPath.read(body, "$.id");
    }

    private static MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder request, String body) {
        return request.contentType(MediaType.APPLICATION_JSON).content(body);
    }

    private static String drinkJson(String name, String price, int stock) {
        return """
                {"name":"%s","description":"Teste","price":%s,"stock":%d}
                """.formatted(name, price, stock);
    }
}
