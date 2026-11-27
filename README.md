# Product Catalog API

Microsserviço de catálogo de produtos construído com Spring Boot, organizado em Clean Architecture com conceitos de DDD. Publica eventos no RabbitMQ a cada criação ou alteração de preço e usa Redis como cache das consultas por ID.

## Stack

- Java 17 e Spring Boot 3.2
- Spring Data JPA, PostgreSQL e Flyway
- RabbitMQ (eventos de domínio)
- Redis (cache)
- Spring Security (HTTP Basic para operações administrativas)
- Bean Validation e respostas de erro no padrão RFC 7807 (`ProblemDetail`)
- JUnit 5, Mockito e AssertJ

## Arquitetura

```
src/main/java/br/com/catalogo
├── domain           # entidades, value objects (Preco, UnidadeManutencaoEstoque) e porta do repositório
├── application      # casos de uso e DTOs
├── infrastructure   # JPA, RabbitMQ, Redis e segurança
└── interfaces/rest  # controllers e tratamento de erros
```

O domínio não depende de framework de persistência: a interface `ProdutoRepository` fica no domínio e é implementada por um adapter JPA na infraestrutura.

## Eventos publicados

Exchange `catalogo.exchange` (topic):

| Routing key | Fila | Quando |
|---|---|---|
| `produto.evento.criado` | `produto.criado.v1` | Produto cadastrado |
| `produto.evento.preco-atualizado` | `produto.preco-atualizado.v1` | Preço alterado |

## Endpoints

| Método | Caminho | Acesso |
|---|---|---|
| GET | `/v1/produtos?page=0&size=10` | Público |
| GET | `/v1/produtos/{id}` | Público (com cache) |
| POST | `/v1/produtos` | ADMIN |
| PATCH | `/v1/produtos/{id}/preco?valor=89.90&moeda=BRL` | ADMIN |
| DELETE | `/v1/produtos/{id}` | ADMIN (inativação lógica) |

Exemplo de cadastro (usuário e senha padrão de desenvolvimento):

```bash
curl -u admin:admin -X POST http://localhost:8080/v1/produtos \
  -H "Content-Type: application/json" \
  -d '{"nome":"Teclado mecânico","preco":349.90,"moeda":"BRL","unidadeManutencaoEstoque":"TEC-001"}'
```

## Como executar

Pré-requisitos: JDK 17, Maven e Docker.

```bash
docker compose up -d     # PostgreSQL, RabbitMQ e Redis
mvn spring-boot:run
```

O schema é criado pelo Flyway na primeira execução. Painel do RabbitMQ: `http://localhost:15672`.

Testes:

```bash
mvn test
```

## Configuração

| Variável | Padrão |
|---|---|
| `DB_URL` / `DB_USER` / `DB_PASSWORD` | `jdbc:postgresql://localhost:5432/catalog_db` / `user` / `password` |
| `REDIS_HOST` / `REDIS_PORT` | `localhost` / `6379` |
| `RABBITMQ_HOST` / `RABBITMQ_USER` / `RABBITMQ_PASSWORD` | `localhost` / `guest` / `guest` |
| `ADMIN_USER` / `ADMIN_PASSWORD` | `admin` / `admin` |
