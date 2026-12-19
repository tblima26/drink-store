package com.thiago.drink_store.web;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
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
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.testcontainers.junit.jupiter.Testcontainers;

import com.thiago.drink_store.TestcontainersConfiguration;
import com.thiago.drink_store.infrastructure.persistence.DrinkDocument;
import com.thiago.drink_store.infrastructure.persistence.StockMovementDocument;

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

    @Autowired
    private MockMvc mvc;

    @Autowired
    private MongoTemplate mongoTemplate;

    /** Adiciona "Authorization: Bearer <token>" com um token obtido no login. */
    private RequestPostProcessor admin;

    @BeforeEach
    void setUp() throws Exception {
        // remove os documentos, mas mantém a coleção e o índice único
        mongoTemplate.remove(new Query(), DrinkDocument.class);
        mongoTemplate.remove(new Query(), StockMovementDocument.class);
        admin = bearer(login("admin-teste", "senha-teste"));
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
    void updatesDrinkButNotItsStock() throws Exception {
        String id = createDrink("Coca-Cola", "5.50", 10);

        // mesmo mandando "stock": 8, o PUT não altera o estoque
        mvc.perform(json(put("/api/drinks/" + id), drinkJson("Coca-Cola Zero", "5.90", 8)).with(admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Coca-Cola Zero"))
                .andExpect(jsonPath("$.price").value(5.90))
                .andExpect(jsonPath("$.stock").value(10));
    }

    @Test
    void deletesDrink() throws Exception {
        String id = createDrink("Coca-Cola", "5.50", 10);

        mvc.perform(delete("/api/drinks/" + id).with(admin)).andExpect(status().isNoContent());
        mvc.perform(get("/api/drinks/" + id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail", containsString("Bebida não encontrada")));
    }

    // ---------- Entradas e saídas ----------

    @Test
    void entryAndExitChangeStock() throws Exception {
        String id = createDrink("Pepsi", "4.50", 10);

        mvc.perform(json(post("/api/drinks/" + id + "/movements"), movementJson("IN", 24)).with(admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock").value(34));

        mvc.perform(json(post("/api/drinks/" + id + "/movements"), movementJson("OUT", 30)).with(admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock").value(4));
    }

    @Test
    void exitGreaterThanStockReturns409() throws Exception {
        String id = createDrink("Pepsi", "4.50", 3);

        mvc.perform(json(post("/api/drinks/" + id + "/movements"), movementJson("OUT", 5)).with(admin))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail", containsString("Estoque insuficiente")));

        mvc.perform(get("/api/drinks/" + id)).andExpect(jsonPath("$.stock").value(3));
    }

    @Test
    void invalidMovementReturns400() throws Exception {
        String id = createDrink("Pepsi", "4.50", 3);

        mvc.perform(json(post("/api/drinks/" + id + "/movements"), "{\"type\":null,\"quantity\":0}").with(admin))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors", hasSize(2)));
    }

    @Test
    void movementOnMissingDrinkReturns404() throws Exception {
        mvc.perform(json(post("/api/drinks/000000000000000000000000/movements"), movementJson("IN", 1)).with(admin))
                .andExpect(status().isNotFound());
    }

    @Test
    void movementWithoutLoginReturns401() throws Exception {
        String id = createDrink("Pepsi", "4.50", 3);

        mvc.perform(json(post("/api/drinks/" + id + "/movements"), movementJson("IN", 1)))
                .andExpect(status().isUnauthorized());
    }

    // ---------- Dashboard ----------

    @Test
    void dashboardShowsTotalsWithoutLogin() throws Exception {
        String coca = createDrink("Coca-Cola", "5.50", 10); // entrada de 10
        createDrink("Pepsi", "4.00", 5);                     // entrada de 5
        createDrink("Sprite", "3.00", 0);                    // sem entrada
        mvc.perform(json(post("/api/drinks/" + coca + "/movements"), movementJson("OUT", 4)).with(admin))
                .andExpect(status().isOk());

        // Coca: 6 × 5,50 = 33,00 | Pepsi: 5 × 4,00 = 20,00 | Sprite: 0
        mvc.perform(get("/api/dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalProducts").value(3))
                .andExpect(jsonPath("$.totalUnits").value(11))
                .andExpect(jsonPath("$.totalStockValue").value(53.00))
                .andExpect(jsonPath("$.outOfStock").value(1))
                .andExpect(jsonPath("$.entries").value(15))
                .andExpect(jsonPath("$.exits").value(4))
                .andExpect(jsonPath("$.period.from", notNullValue()));
    }

    @Test
    void dashboardWithPeriodInThePastHasNoMovements() throws Exception {
        createDrink("Coca-Cola", "5.50", 10);

        mvc.perform(get("/api/dashboard").param("from", "2020-01-01").param("to", "2020-01-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.period.from").value("2020-01-01"))
                .andExpect(jsonPath("$.entries").value(0))
                .andExpect(jsonPath("$.totalUnits").value(10)); // o estoque atual não depende do período
    }

    @Test
    void dashboardRejectsInvalidPeriod() throws Exception {
        mvc.perform(get("/api/dashboard").param("from", "2026-12-10").param("to", "2026-12-01"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/dashboard").param("from", "10/12/2026"))
                .andExpect(status().isBadRequest());
    }

    // ---------- Segurança ----------

    @Test
    void writeWithoutLoginReturns401() throws Exception {
        mvc.perform(json(post("/api/drinks"), drinkJson("Pepsi", "4.50", 1)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void writeWithInvalidTokenReturns401() throws Exception {
        mvc.perform(json(post("/api/drinks"), drinkJson("Pepsi", "4.50", 1)).with(bearer("token-falso")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void loginReturnsBearerToken() throws Exception {
        mvc.perform(json(post("/api/auth/login"), loginJson("admin-teste", "senha-teste")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken", notNullValue()))
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresIn").value(3600));
    }

    @Test
    void loginWithWrongPasswordReturns401() throws Exception {
        mvc.perform(json(post("/api/auth/login"), loginJson("admin-teste", "errada")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Usuário ou senha inválidos"));
    }

    @Test
    void loginWithBlankFieldsReturns400() throws Exception {
        mvc.perform(json(post("/api/auth/login"), loginJson("", "")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors", hasSize(2)));
    }

    @Test
    void allowsCorsPreflightFromAngular() throws Exception {
        mvc.perform(options("/api/drinks")
                        .header(HttpHeaders.ORIGIN, "http://localhost:4200")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "authorization,content-type"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:4200"));
    }

    @Test
    void rejectsCorsFromUnknownOrigin() throws Exception {
        mvc.perform(options("/api/drinks")
                        .header(HttpHeaders.ORIGIN, "http://site-estranho.com")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST"))
                .andExpect(status().isForbidden());
    }

    // ---------- Item 1: mensagens de validação ----------

    @Test
    void invalidBodyListsEachFieldError() throws Exception {
        mvc.perform(json(post("/api/drinks"), "{\"name\":\"\",\"price\":-1}").with(admin))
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
        mvc.perform(json(post("/api/drinks"), "{ isto nao e json").with(admin))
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

        mvc.perform(json(post("/api/drinks"), drinkJson("GUARANA antarctica", "4.50", 15)).with(admin))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail", containsString("Já existe")));
    }

    @Test
    void rejectsRenamingToAnotherDrinksName() throws Exception {
        createDrink("Pepsi", "4.50", 1);
        String spriteId = createDrink("Sprite", "4.50", 1);

        mvc.perform(json(put("/api/drinks/" + spriteId), drinkJson("pépsi", "4.50", 1)).with(admin))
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
        String body = mvc.perform(json(post("/api/drinks"), drinkJson(name, price, stock)).with(admin))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return com.jayway.jsonpath.JsonPath.read(body, "$.id");
    }

    private String login(String username, String password) throws Exception {
        String body = mvc.perform(json(post("/api/auth/login"), loginJson(username, password)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return com.jayway.jsonpath.JsonPath.read(body, "$.accessToken");
    }

    private static RequestPostProcessor bearer(String token) {
        return request -> {
            request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer " + token);
            return request;
        };
    }

    private static String movementJson(String type, int quantity) {
        return """
                {"type":"%s","quantity":%d}
                """.formatted(type, quantity);
    }

    private static String loginJson(String username, String password) {
        return """
                {"username":"%s","password":"%s"}
                """.formatted(username, password);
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
