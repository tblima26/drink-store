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

![Status](https://img.shields.io/badge/status-em_desenvolvimento-yellow?style=flat-square)
![Arquitetura](https://img.shields.io/badge/arquitetura-Clean_Architecture-blueviolet?style=flat-square)
![API](https://img.shields.io/badge/API-REST-informational?style=flat-square)
![Testes](https://img.shields.io/badge/testes-13_passando-success?style=flat-square)
![Último commit](https://img.shields.io/github/last-commit/tblima26/drink-store?style=flat-square&label=%C3%BAltimo%20commit)
![Tamanho](https://img.shields.io/github/repo-size/tblima26/drink-store?style=flat-square&label=tamanho)
![Linguagem](https://img.shields.io/github/languages/top/tblima26/drink-store?style=flat-square)

<br>

[Sobre](#-sobre) •
[Tecnologias](#️-tecnologias) •
[Como rodar](#-como-rodar) •
[Endpoints](#-endpoints) •
[Arquitetura](#️-arquitetura) •
[Testes](#-testes)

</div>

---

## 📖 Sobre

O **Drink Store** é uma API REST que gerencia o catálogo de bebidas de uma loja. Ela foi construída com **Spring Boot 4** seguindo a **Clean Architecture**: as regras de negócio ficam isoladas de frameworks e do banco de dados.

### ✨ Funcionalidades

- ✅ CRUD completo de bebidas (nome, descrição, preço e estoque)
- 🚫 Bloqueio de bebidas duplicadas: nome único, sem diferenciar maiúsculas e minúsculas
- 🔒 Leitura pública; criar, editar e excluir exigem login
- 🛡️ Validação dos dados com mensagens de erro padronizadas ([RFC 9457](https://www.rfc-editor.org/rfc/rfc9457))
- ☁️ Persistência no MongoDB Atlas, com preço armazenado como `Decimal128` (sem erro de arredondamento)
- 🩺 Health check em `/actuator/health`
- 🔑 Configuração por arquivo `.env`, fora do versionamento
- 🧪 Regras de negócio testadas sem depender de banco

---

## 🛠️ Tecnologias

| Tecnologia | Uso no projeto |
|---|---|
| <img src="https://cdn.simpleicons.org/openjdk" width="16"> **Java 17** | Linguagem |
| <img src="https://cdn.simpleicons.org/springboot" width="16"> **Spring Boot 4.2** | Base da aplicação |
| <img src="https://cdn.simpleicons.org/spring" width="16"> **Spring Web MVC** | Endpoints REST |
| <img src="https://cdn.simpleicons.org/mongodb" width="16"> **Spring Data MongoDB** | Acesso ao MongoDB Atlas |
| <img src="https://cdn.simpleicons.org/springsecurity" width="16"> **Spring Security** | Login HTTP Basic |
| <img src="https://cdn.simpleicons.org/spring" width="16"> **Bean Validation** | Validação das requisições |
| <img src="https://cdn.simpleicons.org/spring" width="16"> **Spring Boot Actuator** | Health check |
| <img src="https://cdn.simpleicons.org/dotenv" width="16"> **springboot4-dotenv** | Leitura do arquivo `.env` |
| <img src="https://cdn.simpleicons.org/junit5" width="16"> **JUnit 5** | Testes |
| <img src="https://cdn.simpleicons.org/apachemaven" width="16"> **Maven Wrapper** | Build, sem precisar instalar o Maven |

---

## 🚀 Como rodar

### Pré-requisitos

- ☕ **JDK 17** ou superior
- 🍃 Conta no [MongoDB Atlas](https://www.mongodb.com/atlas) com um cluster criado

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

---

## 📡 Endpoints

| Método | Rota | Login | Descrição | Sucesso |
|:---:|---|:---:|---|:---:|
| ![GET](https://img.shields.io/badge/GET-0F9D58?style=flat-square) | `/api/drinks` | 🌐 | Lista todas as bebidas | `200` |
| ![GET](https://img.shields.io/badge/GET-0F9D58?style=flat-square) | `/api/drinks/{id}` | 🌐 | Busca uma bebida pelo id | `200` |
| ![POST](https://img.shields.io/badge/POST-F4B400?style=flat-square) | `/api/drinks` | 🔒 | Cadastra uma bebida | `201` |
| ![PUT](https://img.shields.io/badge/PUT-4285F4?style=flat-square) | `/api/drinks/{id}` | 🔒 | Atualiza uma bebida | `200` |
| ![DELETE](https://img.shields.io/badge/DELETE-DB4437?style=flat-square) | `/api/drinks/{id}` | 🔒 | Exclui uma bebida | `204` |
| ![GET](https://img.shields.io/badge/GET-0F9D58?style=flat-square) | `/actuator/health` | 🌐 | Status da aplicação | `200` |

🌐 público · 🔒 exige login HTTP Basic com `ADMIN_USERNAME` e `ADMIN_PASSWORD` do `.env`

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
| `name` | texto | obrigatório, até 100 caracteres |
| `description` | texto | opcional, até 500 caracteres |
| `price` | decimal | obrigatório, maior ou igual a zero |
| `stock` | inteiro | maior ou igual a zero |

<details>
<summary><b>💡 Exemplos com curl</b> (clique para abrir)</summary>

<br>

**Cadastrar uma bebida**

```bash
curl -u admin:SUA_SENHA -X POST http://localhost:8080/api/drinks \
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
  "stock": 10
}
```

**Listar as bebidas**

```bash
curl http://localhost:8080/api/drinks
```

**Atualizar uma bebida**

```bash
curl -u admin:SUA_SENHA -X PUT http://localhost:8080/api/drinks/6b25a4bf97958bc836e62ed6 \
  -H "Content-Type: application/json" \
  -d '{"name":"Coca-Cola Zero","description":"Lata 350ml","price":5.90,"stock":8}'
```

**Excluir uma bebida**

```bash
curl -u admin:SUA_SENHA -X DELETE http://localhost:8080/api/drinks/6b25a4bf97958bc836e62ed6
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
  "detail": "Bebida nao encontrada: 6b25a4bf97958bc836e62ed6"
}
```

| Status | Quando acontece |
|:---:|---|
| `400` | Dados inválidos (nome vazio, preço ou estoque negativo) |
| `401` | Rota protegida sem login ou com senha errada |
| `404` | Bebida não encontrada |
| `409` | Já existe uma bebida com o mesmo nome (sem diferenciar maiúsculas e minúsculas) |

</details>

---

## 🏛️ Arquitetura

O projeto segue a **Clean Architecture**: o código é dividido em camadas, e as dependências sempre apontam **para dentro**, em direção ao domínio.

```mermaid
flowchart LR
    Client([👤 Cliente HTTP]) --> Web

    subgraph Web["🌐 web"]
        Controller[DrinkController]
    end

    subgraph App["⚙️ application"]
        Service[DrinkService]
    end

    subgraph Domain["💎 domain"]
        Drink[Drink]
        Port[[DrinkRepository]]
    end

    subgraph Infra["🔌 infrastructure"]
        Adapter[MongoDrinkRepository]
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
| ⚙️ `application` | Casos de uso (criar, listar, editar, excluir) | `domain` |
| 🔌 `infrastructure` | MongoDB, segurança e configuração do Spring | `domain`, `application` |
| 🌐 `web` | Controller REST, DTOs e tratamento de erros | `application`, `domain` |

<details>
<summary><b>📂 Estrutura de pastas</b> (clique para abrir)</summary>

<br>

```
src/main/java/com/thiago/drink_store
├── 💎 domain/
│   ├── model/                Drink (entidade e validações)
│   ├── repository/           DrinkRepository (interface / porta)
│   └── exception/            DrinkNotFoundException
├── ⚙️ application/
│   └── DrinkService          Casos de uso
├── 🔌 infrastructure/
│   ├── persistence/          DrinkDocument, MongoDrinkRepository
│   └── config/               SecurityConfig, UseCaseConfig, MongoConnectionCheck
└── 🌐 web/
    ├── DrinkController       Endpoints REST
    ├── GlobalExceptionHandler
    └── dto/                  DrinkRequest, DrinkResponse
```

</details>

> [!NOTE]
> **Por que isso importa?** As regras de negócio (por exemplo, "preço não pode ser negativo") podem ser testadas sem banco nem servidor. E trocar o MongoDB por outro banco exige mudar apenas `infrastructure/persistence`.

---

## 🧪 Testes

```bash
./mvnw test
```

| Teste | O que cobre | Precisa do Atlas? |
|---|---|:---:|
| `DrinkTest` | Regras da entidade `Drink` | ❌ |
| `DrinkServiceTest` | Casos de uso, com repositório em memória | ❌ |
| `DrinkStoreApplicationTests` | Sobe a aplicação inteira | ✅ |

---

<div align="center">

Feito com ☕ e 🍹 por **[tblima26](https://github.com/tblima26)**

⭐ Se este projeto te ajudou, deixe uma estrela!

</div>
