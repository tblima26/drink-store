# 🍹 Drink Store

API REST para gerenciar o catálogo de uma loja de bebidas: cadastrar, listar, editar e excluir bebidas, com os dados salvos no MongoDB Atlas.

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2-brightgreen)
![MongoDB](https://img.shields.io/badge/MongoDB-Atlas-green)

## Tecnologias

- **Java 17** e **Spring Boot 4.2**
- **Spring Web MVC**: API REST
- **Spring Data MongoDB**: persistência no MongoDB Atlas
- **Spring Security**: login HTTP Basic nas rotas de escrita
- **Bean Validation**: validação dos dados de entrada
- **Spring Boot Actuator**: health check
- **springboot4-dotenv**: leitura das variáveis do arquivo `.env`
- **JUnit 5**: testes

## Pré-requisitos

- JDK 17 ou superior
- Uma conta no [MongoDB Atlas](https://www.mongodb.com/atlas) com um cluster criado

O Maven não precisa ser instalado: o projeto já traz o Maven Wrapper (`mvnw`).

## Como rodar

1. **Clone o repositório**

   ```bash
   git clone https://github.com/tblima26/drink-store.git
   cd drink-store
   ```

2. **Crie o arquivo `.env`** na raiz do projeto:

   ```properties
   # MongoDB Atlas (Database > Connect > Drivers)
   MONGODB_URI=mongodb+srv://USUARIO:SENHA@SEU-CLUSTER.mongodb.net/

   # Credenciais do admin da API (usadas em POST/PUT/DELETE)
   ADMIN_USERNAME=admin
   ADMIN_PASSWORD=troque-esta-senha
   ```

   > O `.env` contém senhas e está no `.gitignore`. Nunca faça commit dele.

3. **Libere o seu IP no Atlas**: **Security > Network Access > Add Current IP Address**.

4. **Inicie a aplicação**

   ```bash
   ./mvnw spring-boot:run        # Linux/macOS
   mvnw.cmd spring-boot:run      # Windows
   ```

   A API sobe em `http://localhost:8080`. No log deve aparecer `MongoDB conectado. Banco: drink-store`.

## Endpoints

| Método | Rota               | Login | Descrição                  | Sucesso |
|--------|--------------------|:-----:|----------------------------|---------|
| GET    | `/api/drinks`      |  não  | Lista todas as bebidas     | 200     |
| GET    | `/api/drinks/{id}` |  não  | Busca uma bebida pelo id   | 200     |
| POST   | `/api/drinks`      |  sim  | Cadastra uma bebida        | 201     |
| PUT    | `/api/drinks/{id}` |  sim  | Atualiza uma bebida        | 200     |
| DELETE | `/api/drinks/{id}` |  sim  | Exclui uma bebida          | 204     |
| GET    | `/actuator/health` |  não  | Status da aplicação        | 200     |

As rotas com login usam HTTP Basic com o `ADMIN_USERNAME` e o `ADMIN_PASSWORD` do `.env`.

### Corpo da requisição (POST e PUT)

```json
{
  "name": "Coca-Cola",
  "description": "Lata 350ml",
  "price": 5.50,
  "stock": 10
}
```

| Campo         | Regra                                  |
|---------------|----------------------------------------|
| `name`        | obrigatório, até 100 caracteres        |
| `description` | opcional, até 500 caracteres           |
| `price`       | obrigatório, maior ou igual a zero     |
| `stock`       | inteiro maior ou igual a zero          |

### Exemplos

Cadastrar uma bebida:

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

Listar as bebidas:

```bash
curl http://localhost:8080/api/drinks
```

### Erros

Os erros seguem o formato padrão [ProblemDetail (RFC 9457)](https://www.rfc-editor.org/rfc/rfc9457):

```json
{
  "status": 404,
  "title": "Not Found",
  "detail": "Bebida nao encontrada: 6b25a4bf97958bc836e62ed6"
}
```

| Status | Quando acontece                              |
|--------|----------------------------------------------|
| 400    | Dados inválidos (nome vazio, preço negativo) |
| 401    | Rota de escrita sem login ou com senha errada |
| 404    | Bebida não encontrada                         |

## Arquitetura

O projeto segue a **Clean Architecture**: o código é separado em camadas, e as dependências sempre apontam para dentro, em direção ao domínio.

```
src/main/java/com/thiago/drink_store
├── domain/                  Regras de negócio. Java puro, sem Spring.
│   ├── model/               Drink: entidade e validações
│   ├── repository/          DrinkRepository: interface (porta)
│   └── exception/           DrinkNotFoundException
├── application/             Casos de uso (DrinkService). Só conhece o domínio.
├── infrastructure/          Detalhes técnicos.
│   ├── persistence/         Implementação do repositório com MongoDB
│   └── config/              Segurança, registro de beans, checagem do Mongo
└── web/                     Entrada HTTP: controller, DTOs, tratamento de erros
```

```
web  ──►  application  ──►  domain  ◄──  infrastructure
```

Na prática:

- As regras de negócio (por exemplo, "preço não pode ser negativo") ficam em `domain` e podem ser testadas sem banco nem servidor.
- Trocar o MongoDB por outro banco exige mudar apenas `infrastructure/persistence`.

## Testes

```bash
./mvnw test
```

| Teste                        | O que cobre                         | Precisa do Atlas? |
|------------------------------|-------------------------------------|:-----------------:|
| `DrinkTest`                  | Regras da entidade `Drink`          | não               |
| `DrinkServiceTest`           | Casos de uso, com repositório em memória | não          |
| `DrinkStoreApplicationTests` | Sobe a aplicação inteira            | sim               |
