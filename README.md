# drink-store

API REST de uma loja de bebidas, feita com Spring Boot 4, Java 17 e MongoDB Atlas.

## Como rodar

1. Crie um arquivo `.env` na raiz do projeto (ele está no `.gitignore` e nunca deve ser commitado):

   ```properties
   # MongoDB Atlas (Database > Connect > Drivers)
   MONGODB_URI=mongodb+srv://USUARIO:SENHA@SEU-CLUSTER.mongodb.net/

   # Credenciais do admin da API (usadas para POST/PUT/DELETE)
   ADMIN_USERNAME=admin
   ADMIN_PASSWORD=troque-esta-senha
   ```

2. No Atlas, libere o seu IP em **Security > Network Access**.

3. Rode:

   ```bash
   ./mvnw spring-boot:run      # Windows: mvnw.cmd spring-boot:run
   ```

A API sobe em `http://localhost:8080`.

## Endpoints

| Método | Rota                | Login? | Descrição            |
|--------|---------------------|--------|----------------------|
| GET    | `/api/drinks`       | não    | Lista as bebidas     |
| GET    | `/api/drinks/{id}`  | não    | Busca uma bebida     |
| POST   | `/api/drinks`       | sim    | Cria uma bebida      |
| PUT    | `/api/drinks/{id}`  | sim    | Atualiza uma bebida  |
| DELETE | `/api/drinks/{id}`  | sim    | Exclui uma bebida    |
| GET    | `/actuator/health`  | não    | Status da aplicação  |

O login é HTTP Basic, com `ADMIN_USERNAME` e `ADMIN_PASSWORD` do `.env`. Exemplo:

```bash
curl -u admin:SENHA -X POST http://localhost:8080/api/drinks \
  -H "Content-Type: application/json" \
  -d '{"name":"Coca-Cola","description":"Lata 350ml","price":5.50,"stock":10}'
```

## Arquitetura

O projeto segue Clean Architecture: as dependências apontam sempre para dentro, para o domínio.

```
com.thiago.drink_store
├── domain/                 Regras de negócio. Java puro, sem Spring.
│   ├── model/              Drink (entidade e validações)
│   ├── repository/         DrinkRepository (interface/porta)
│   └── exception/          DrinkNotFoundException
├── application/            Casos de uso (DrinkService). Só conhece o domínio.
├── infrastructure/         Detalhes técnicos.
│   ├── persistence/        Implementação do repositório com MongoDB
│   └── config/             Spring: segurança, beans, checagem do Mongo
└── web/                    Entrada HTTP: controller, DTOs, tratamento de erros
```

Trocar o MongoDB por outro banco, por exemplo, exige mudar apenas `infrastructure/persistence`.

## Testes

```bash
./mvnw test
```

Os testes de `domain` e `application` rodam sem banco. O `DrinkStoreApplicationTests` sobe a aplicação inteira e precisa do `.env` e do Atlas acessível.
