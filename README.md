<div align="center">

# 🍹 Drink Store API

**API REST para gerenciar o catálogo de uma loja de bebidas**<br>
Cadastre, liste, edite e exclua bebidas, com os dados salvos na nuvem pelo MongoDB Atlas.

<br>

![Java](https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.2-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring_Security-6DB33F?style=for-the-badge&logo=springsecurity&logoColor=white)
![MongoDB](https://img.shields.io/badge/MongoDB_Atlas-47A248?style=for-the-badge&logo=mongodb&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![JUnit5](https://img.shields.io/badge/JUnit_5-25A162?style=for-the-badge&logo=junit5&logoColor=white)
![Swagger](https://img.shields.io/badge/Swagger-85EA2D?style=for-the-badge&logo=swagger&logoColor=black)
![Testcontainers](https://img.shields.io/badge/Testcontainers-2496ED?style=for-the-badge&logo=docker&logoColor=white)
![GitHub Actions](https://img.shields.io/badge/GitHub_Actions-2088FF?style=for-the-badge&logo=githubactions&logoColor=white)

[![CI](https://github.com/tblima26/drink-store/actions/workflows/ci.yml/badge.svg)](https://github.com/tblima26/drink-store/actions/workflows/ci.yml)
![Status](https://img.shields.io/badge/status-em_desenvolvimento-yellow?style=flat-square)
![Arquitetura](https://img.shields.io/badge/arquitetura-Clean_Architecture-blueviolet?style=flat-square)
![API](https://img.shields.io/badge/API-REST-informational?style=flat-square)
![Testes](https://img.shields.io/badge/testes-35-success?style=flat-square)
![Último commit](https://img.shields.io/github/last-commit/tblima26/drink-store?style=flat-square&label=%C3%BAltimo%20commit)
![Tamanho](https://img.shields.io/github/repo-size/tblima26/drink-store?style=flat-square&label=tamanho)
![Linguagem](https://img.shields.io/github/languages/top/tblima26/drink-store?style=flat-square)

<br>

[Sobre](#-sobre) •
[Tecnologias](#️-tecnologias) •
[Como rodar](#-como-rodar) •
[Endpoints](#-endpoints) •
[Swagger](#-documentação-interativa-swagger) •
[Arquitetura](#️-arquitetura) •
[Testes](#-testes)

</div>

---

## 📖 Sobre

O **Drink Store** é uma API REST que gerencia o catálogo de bebidas de uma loja. Ela foi construída com **Spring Boot 4** seguindo a **Clean Architecture**: as regras de negócio ficam isoladas de frameworks e do banco de dados.

### ✨ Funcionalidades

- ✅ CRUD completo de bebidas (nome, descrição, preço e estoque)
- 📦 **Entradas e saídas** de estoque, com bloqueio de saída maior que o estoque (seguro mesmo com requisições simultâneas)
- 📊 **Dashboard**: valor total do estoque, unidades, produtos zerados e entradas/saídas no período
- 📄 Listagem **paginada**, com **filtros** (nome, faixa de preço, em estoque) e **ordenação**
- 🚫 Bloqueio de bebidas duplicadas: nome único, sem diferenciar maiúsculas, minúsculas **e acentos** ("guarana" = "Guaraná")
- 🕒 Datas de cadastro e de última alteração preenchidas automaticamente
- 🔒 Leitura pública; criar, editar e excluir exigem token JWT (login em `/api/auth/login`)
- 🌍 CORS liberado para o front (por padrão, Angular em `http://localhost:4200`)
- 🛡️ Validação que aponta **cada campo inválido**, com erros no padrão [RFC 9457](https://www.rfc-editor.org/rfc/rfc9457)
- 📘 Documentação interativa com **Swagger UI**
- ☁️ Persistência no MongoDB Atlas, com preço armazenado como `Decimal128` (sem erro de arredondamento)
- 🩺 Health check em `/actuator/health`
- 🔑 Configuração por arquivo `.env`, fora do versionamento
- 🧪 64 testes: unidade (sem banco) e integração (MongoDB real no Docker), rodando no GitHub Actions a cada push

---

## 🛠️ Tecnologias

| Tecnologia | Uso no projeto |
|---|---|
| <img src="https://cdn.simpleicons.org/openjdk" width="16"> **Java 17** | Linguagem |
| <img src="https://cdn.simpleicons.org/springboot" width="16"> **Spring Boot 4.2** | Base da aplicação |
| <img src="https://cdn.simpleicons.org/spring" width="16"> **Spring Web MVC** | Endpoints REST |
| <img src="https://cdn.simpleicons.org/mongodb" width="16"> **Spring Data MongoDB** | Acesso ao MongoDB Atlas |
| <img src="https://cdn.simpleicons.org/springsecurity" width="16"> **Spring Security** | Login com token JWT (HS256) e CORS |
| <img src="https://cdn.simpleicons.org/spring" width="16"> **Bean Validation** | Validação das requisições |
| <img src="https://cdn.simpleicons.org/spring" width="16"> **Spring Boot Actuator** | Health check |
| <img src="https://cdn.simpleicons.org/dotenv" width="16"> **springboot4-dotenv** | Leitura do arquivo `.env` |
| <img src="https://cdn.simpleicons.org/swagger" width="16"> **springdoc-openapi** | Documentação OpenAPI e Swagger UI |
| <img src="https://cdn.simpleicons.org/junit5" width="16"> **JUnit 5** | Testes |
| <img src="https://cdn.simpleicons.org/docker" width="16"> **Testcontainers** | MongoDB temporário no Docker para os testes de integração |
| <img src="https://cdn.simpleicons.org/githubactions" width="16"> **GitHub Actions** | CI: compila e roda os testes a cada push |
| <img src="https://cdn.simpleicons.org/apachemaven" width="16"> **Maven Wrapper** | Build, sem precisar instalar o Maven |

---

## 🚀 Como rodar

### Pré-requisitos

- ☕ **JDK 17** ou superior
- 🍃 Conta no [MongoDB Atlas](https://www.mongodb.com/atlas) com um cluster criado
- 🐳 [Docker](https://www.docker.com/) (opcional), só para rodar os testes de integração

### Passo a passo

**1. Clone o repositório**

```bash
git clone https://github.com/tblima26/drink-store.git
cd drink-store
```

**2. Crie o arquivo `.env` na raiz do projeto**

```properties
# MongoDB Atlas (Database > Connect > Drivers)
MONGODB_URI=mongodb+srv://USUARIO:SENHA@SEU-CLUSTER.mongodb.net/

# Credenciais do admin da API (usadas em POST/PUT/DELETE)
ADMIN_USERNAME=admin
ADMIN_PASSWORD=troque-esta-senha

# Chave que assina os tokens JWT (mínimo 32 caracteres)
# Gere uma com: openssl rand -base64 48
JWT_SECRET=cole-aqui-uma-chave-aleatoria-longa

# Opcionais
# JWT_EXPIRATION=1h
# CORS_ALLOWED_ORIGINS=http://localhost:4200,https://meu-front.com
# APP_TIMEZONE=America/Sao_Paulo
```

> [!CAUTION]
> O `.env` contém senhas e já está no `.gitignore`. **Nunca** faça commit dele.

**3. Libere o seu IP no Atlas**

Acesse **Security → Network Access → Add Current IP Address**.

> [!TIP]
> Se aparecer o erro `SSLException: Received fatal alert: internal_error`, quase sempre é porque o IP não foi liberado.

**4. Inicie a aplicação**

```bash
./mvnw spring-boot:run        # Linux / macOS
mvnw.cmd spring-boot:run      # Windows
```

A API sobe em **http://localhost:8080**. Quando der certo, o log mostra:

```
MongoDB conectado. Banco: drink-store | Colecoes: [...]
```

Para explorar e testar a API pelo navegador, abra **http://localhost:8080/swagger-ui.html**.

---

## 📡 Endpoints

| Método | Rota | Login | Descrição | Sucesso |
|:---:|---|:---:|---|:---:|
| ![GET](https://img.shields.io/badge/GET-0F9D58?style=flat-square) | `/api/drinks` | 🌐 | Lista bebidas (paginado, com filtros) | `200` |
| ![GET](https://img.shields.io/badge/GET-0F9D58?style=flat-square) | `/api/drinks/{id}` | 🌐 | Busca uma bebida pelo id | `200` |
| ![POST](https://img.shields.io/badge/POST-F4B400?style=flat-square) | `/api/auth/login` | 🌐 | Faz login e devolve um token JWT | `200` |
| ![POST](https://img.shields.io/badge/POST-F4B400?style=flat-square) | `/api/drinks` | 🔒 | Cadastra uma bebida | `201` |
| ![PUT](https://img.shields.io/badge/PUT-4285F4?style=flat-square) | `/api/drinks/{id}` | 🔒 | Atualiza nome, descrição e preço | `200` |
| ![POST](https://img.shields.io/badge/POST-F4B400?style=flat-square) | `/api/drinks/{id}/movements` | 🔒 | Entrada ou saída de estoque | `200` |
| ![DELETE](https://img.shields.io/badge/DELETE-DB4437?style=flat-square) | `/api/drinks/{id}` | 🔒 | Exclui uma bebida | `204` |
| ![GET](https://img.shields.io/badge/GET-0F9D58?style=flat-square) | `/api/dashboard` | 🌐 | Resumo do estoque e das movimentações | `200` |
| ![GET](https://img.shields.io/badge/GET-0F9D58?style=flat-square) | `/actuator/health` | 🌐 | Status da aplicação | `200` |
| ![GET](https://img.shields.io/badge/GET-0F9D58?style=flat-square) | `/swagger-ui.html` | 🌐 | Documentação interativa | `200` |

🌐 público · 🔒 exige o header `Authorization: Bearer <token>`

### 🔐 Login e token JWT

**1. Faça login** com o `ADMIN_USERNAME` e o `ADMIN_PASSWORD` do `.env`:

```http
POST /api/auth/login
Content-Type: application/json

{ "username": "admin", "password": "troque-esta-senha" }
```

Resposta:

```json
{ "accessToken": "eyJhbGciOiJIUzI1NiJ9...", "tokenType": "Bearer", "expiresIn": 3600 }
```

**2. Envie o token** nas rotas 🔒:

```http
POST /api/drinks
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

O token vale 1 hora (`JWT_EXPIRATION`). Depois disso a API responde `401` e é preciso fazer login de novo.

### 🔎 Listagem: paginação, filtros e ordenação

Todos os parâmetros de `GET /api/drinks` são opcionais e podem ser combinados.

| Parâmetro | Exemplo | Padrão | O que faz |
|---|---|:---:|---|
| `name` | `coca` | — | Nome **contém** o texto (sem diferenciar maiúsculas) |
| `minPrice` | `4.00` | — | Preço maior ou igual |
| `maxPrice` | `10.00` | — | Preço menor ou igual |
| `inStock` | `true` | — | `true` = só com estoque · `false` = só sem estoque |
| `page` | `0` | `0` | Página, começando em 0 |
| `size` | `20` | `20` | Itens por página (1 a 100) |
| `sort` | `price` | `name` | `name`, `price`, `stock`, `createdAt` ou `updatedAt` |
| `direction` | `desc` | `asc` | `asc` (crescente) ou `desc` (decrescente) |

Exemplo: as 5 bebidas mais caras em estoque.

```
GET /api/drinks?inStock=true&sort=price&direction=desc&size=5
```

A resposta vem dentro de uma página:

```json
{
  "content": [
    { "id": "6b25aac99285844f988f99ff", "name": "Monster Energy", "description": "Lata 473ml", "price": 11.90, "stock": 8,
      "createdAt": "2026-12-18T22:10:05.123Z", "updatedAt": "2026-12-18T22:10:05.123Z" }
  ],
  "page": 0,
  "size": 5,
  "totalElements": 8,
  "totalPages": 2
}
```

### 📝 Corpo da requisição (POST e PUT)

```json
{
  "name": "Coca-Cola",
  "description": "Lata 350ml",
  "price": 5.50,
  "stock": 10
}
```

| Campo | Tipo | Regra |
|---|---|---|
| `name` | texto | obrigatório, até 100 caracteres, único (ignora maiúsculas e acentos) |
| `description` | texto | opcional, até 500 caracteres |
| `price` | decimal | obrigatório, maior ou igual a zero, até 2 casas decimais |
| `stock` | inteiro | **só no cadastro (POST)**: estoque inicial, maior ou igual a zero. É registrado como uma entrada |

`id`, `createdAt` e `updatedAt` são gerados pela API e não devem ser enviados.

> [!IMPORTANT]
> O `PUT` altera só nome, descrição e preço. Se o corpo trouxer `stock`, ele é ignorado: o estoque muda **apenas** por entrada e saída.

### 📦 Entradas e saídas de estoque

```http
POST /api/drinks/{id}/movements
Authorization: Bearer <token>

{ "type": "IN", "quantity": 24 }
```

| Campo | Regra |
|---|---|
| `type` | `IN` (entrada, soma ao estoque) ou `OUT` (saída, subtrai do estoque) |
| `quantity` | inteiro maior que zero |

A resposta é a bebida com o estoque atualizado. Uma saída maior que o estoque disponível é recusada com `409` e nada é alterado. A conferência e a subtração são feitas pelo MongoDB numa única operação, então duas saídas simultâneas nunca deixam o estoque negativo.

Cada movimentação fica salva na coleção `stock_movements`, que alimenta o dashboard.

### 📊 Dashboard

```http
GET /api/dashboard?from=2026-12-01&to=2026-12-31
```

```json
{
  "totalProducts": 42,
  "totalUnits": 3150,
  "totalStockValue": 18750.00,
  "outOfStock": 3,
  "period": { "from": "2026-12-01", "to": "2026-12-31" },
  "entries": 1200,
  "exits": 850
}
```

| Campo | O que é |
|---|---|
| `totalProducts` | bebidas cadastradas |
| `totalUnits` | soma do estoque de todas as bebidas |
| `totalStockValue` | soma de `preço × estoque` |
| `outOfStock` | bebidas com estoque zero |
| `entries` / `exits` | unidades que entraram e saíram no período |

`from` e `to` são opcionais (formato `AAAA-MM-DD`, `to` inclusive). Sem eles, o período vai do dia 1 do mês atual até hoje. Os dias seguem o fuso de `APP_TIMEZONE` (padrão `America/Sao_Paulo`). Os totais do estoque são sempre os de agora; só `entries` e `exits` dependem do período.

<details>
<summary><b>💡 Exemplos com curl</b> (clique para abrir)</summary>

<br>

**Fazer login e guardar o token**

```bash
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"SUA_SENHA"}' | sed 's/.*"accessToken":"\([^"]*\)".*/\1/')
```

**Cadastrar uma bebida**

```bash
curl -X POST http://localhost:8080/api/drinks \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"name":"Coca-Cola","description":"Lata 350ml","price":5.50,"stock":10}'
```

Resposta `201 Created`:

```json
{
  "id": "6b25a4bf97958bc836e62ed6",
  "name": "Coca-Cola",
  "description": "Lata 350ml",
  "price": 5.50,
  "stock": 10,
  "createdAt": "2026-12-18T22:10:05.123Z",
  "updatedAt": "2026-12-18T22:10:05.123Z"
}
```

**Listar as bebidas**

```bash
curl http://localhost:8080/api/drinks
curl "http://localhost:8080/api/drinks?name=coca&inStock=true"
curl "http://localhost:8080/api/drinks?minPrice=4&maxPrice=6&sort=price"
```

**Atualizar uma bebida**

```bash
curl -X PUT http://localhost:8080/api/drinks/6b25a4bf97958bc836e62ed6 \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"name":"Coca-Cola Zero","description":"Lata 350ml","price":5.90}'
```

**Dar entrada de 24 unidades**

```bash
curl -X POST http://localhost:8080/api/drinks/6b25a4bf97958bc836e62ed6/movements \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"type":"IN","quantity":24}'
```

**Ver o dashboard**

```bash
curl "http://localhost:8080/api/dashboard?from=2026-12-01&to=2026-12-31"
```

**Excluir uma bebida**

```bash
curl -X DELETE http://localhost:8080/api/drinks/6b25a4bf97958bc836e62ed6 \
  -H "Authorization: Bearer $TOKEN"
```

</details>

<details>
<summary><b>⚠️ Respostas de erro</b> (clique para abrir)</summary>

<br>

Os erros seguem o formato padrão **ProblemDetail** ([RFC 9457](https://www.rfc-editor.org/rfc/rfc9457)):

```json
{
  "status": 404,
  "title": "Not Found",
  "detail": "Bebida não encontrada: 6b25a4bf97958bc836e62ed6"
}
```

Quando o corpo tem campos inválidos, a resposta lista **cada campo e o motivo**:

```json
{
  "status": 400,
  "title": "Bad Request",
  "detail": "Um ou mais campos estão inválidos",
  "errors": [
    { "field": "name",  "message": "é obrigatório" },
    { "field": "price", "message": "deve ser maior ou igual a 0" },
    { "field": "stock", "message": "é obrigatório" }
  ]
}
```

| Status | Quando acontece |
|:---:|---|
| `400` | Campos inválidos, JSON mal formatado ou parâmetro de listagem inválido (ex.: `?sort=xyz`, `?minPrice=abc`) |
| `401` | Login com usuário ou senha errados, ou rota 🔒 sem token, com token inválido ou expirado |
| `404` | Bebida não encontrada |
| `409` | Já existe uma bebida com o mesmo nome (sem diferenciar maiúsculas, minúsculas e acentos), ou saída maior que o estoque |

</details>

---

## 📘 Documentação interativa (Swagger)

Com a aplicação rodando, abra **http://localhost:8080/swagger-ui.html**. A página lista todas as rotas, os parâmetros e os formatos de resposta, e permite testar a API direto no navegador:

1. Execute `POST /api/auth/login` com o `ADMIN_USERNAME` e o `ADMIN_PASSWORD` do `.env` e copie o `accessToken`.
2. Clique em **Authorize** e cole o token.
3. Abra uma rota, clique em **Try it out**, preencha os campos e clique em **Execute**.

A especificação OpenAPI em JSON fica em `/v3/api-docs`. Ela pode ser importada no Postman.

---

## 🏛️ Arquitetura

O projeto segue a **Clean Architecture**: o código é dividido em camadas, e as dependências sempre apontam **para dentro**, em direção ao domínio.

```mermaid
flowchart LR
    Client([👤 Cliente HTTP]) --> Web

    subgraph Web["🌐 web"]
        Controller[DrinkController<br/>DashboardController]
    end

    subgraph App["⚙️ application"]
        Service[DrinkService<br/>DashboardService]
    end

    subgraph Domain["💎 domain"]
        Drink[Drink]
        Port[[DrinkRepository<br/>StockMovementRepository]]
    end

    subgraph Infra["🔌 infrastructure"]
        Adapter[MongoDrinkRepository<br/>MongoStockMovementRepository]
    end

    Controller --> Service
    Service --> Drink
    Service --> Port
    Adapter -. implementa .-> Port
    Adapter --> DB[(🍃 MongoDB Atlas)]
```

| Camada | Responsabilidade | Depende de |
|---|---|---|
| 💎 `domain` | Regras de negócio. Java puro, sem Spring | nada |
| ⚙️ `application` | Casos de uso (criar, listar, editar, excluir, movimentar estoque, dashboard) | `domain` |
| 🔌 `infrastructure` | MongoDB, segurança e configuração do Spring | `domain`, `application` |
| 🌐 `web` | Controller REST, DTOs e tratamento de erros | `application`, `domain` |

<details>
<summary><b>📂 Estrutura de pastas</b> (clique para abrir)</summary>

<br>

```
src/main/java/com/thiago/drink_store
├── 💎 domain/
│   ├── model/                Drink (entidade e validações), DrinkFilter,
│   │                         DrinkSortField, PageQuery, PageResult,
│   │                         StockMovement, MovementType, InventoryTotals,
│   │                         MovementTotals, DashboardSummary
│   ├── repository/           DrinkRepository, StockMovementRepository (portas)
│   └── exception/            DrinkNotFoundException, DrinkAlreadyExistsException,
│                             InsufficientStockException
├── ⚙️ application/
│   ├── DrinkService          Casos de uso das bebidas e do estoque
│   └── DashboardService      Números do dashboard
├── 🔌 infrastructure/
│   ├── persistence/          DrinkDocument, MongoDrinkRepository,
│   │                         DrinkIndexInitializer (índice de nome único),
│   │                         StockMovementDocument, MongoStockMovementRepository
│   ├── security/             JwtTokenService (gera os tokens)
│   └── config/               SecurityConfig (JWT, CORS), OpenApiConfig,
│                             UseCaseConfig, MongoConnectionCheck
└── 🌐 web/
    ├── DrinkController       Endpoints REST
    ├── AuthController        Login (POST /api/auth/login)
    ├── DashboardController   GET /api/dashboard
    ├── GlobalExceptionHandler
    └── dto/                  DrinkRequest, DrinkUpdateRequest, DrinkResponse,
                              PageResponse, StockMovementRequest,
                              DashboardResponse, LoginRequest, LoginResponse
```

</details>

> [!NOTE]
> **Por que isso importa?** As regras de negócio (por exemplo, "preço não pode ser negativo") podem ser testadas sem banco nem servidor. E trocar o MongoDB por outro banco exige mudar apenas `infrastructure/persistence`.

---

## 🧪 Testes

```bash
./mvnw test
```

| Teste | O que cobre | Qtd. | Precisa de |
|---|---|:---:|---|
| `DrinkTest` | Regras do domínio: entidade, movimentação, filtros, paginação | 12 | nada |
| `DrinkServiceTest` | Casos de uso, incluindo entradas e saídas, com repositórios em memória | 15 | nada |
| `DashboardServiceTest` | Totais do dashboard, período padrão e limites dos dias no fuso | 4 | nada |
| `JwtSecurityTest` | Geração e validação do token: assinatura, expiração e tamanho da chave | 4 | nada |
| `DrinkApiIntegrationTest` | A API de ponta a ponta: CRUD, entradas e saídas, dashboard, login JWT, CORS, validação, paginação, filtros, ordenação, duplicidade e Swagger | 28 | Docker |
| `DrinkStoreApplicationTests` | Sobe a aplicação inteira | 1 | Docker |

Os testes de integração usam o **Testcontainers**, que sobe um MongoDB temporário no Docker. Eles **não** usam o Atlas nem o `.env`. Se o Docker não estiver rodando, esses testes são pulados, e os demais rodam normalmente.

A cada push na `main`, o **GitHub Actions** roda todos os testes. O resultado aparece no badge **CI** no topo desta página.

---

<div align="center">

Feito com ☕ e 🍹 por **[tblima26](https://github.com/tblima26)**

⭐ Se este projeto te ajudou, deixe uma estrela!

</div>
