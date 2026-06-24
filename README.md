# Workshop SOLID com Spring Boot

Projeto didatico para demonstrar a evolucao de uma API Spring Boot inicialmente acoplada ate uma estrutura orientada por SOLID e arquitetura hexagonal.

## Etapa atual

Este reposititorio esta na **Etapa 1: API sem SOLID**.

Base tecnica criada na etapa 0:

- Spring Boot 4.1.0 com Java 17
- Spring Web MVC
- Spring Data JPA
- Bean Validation
- PostgreSQL
- Docker Compose
- JUnit, Mockito e Spring Boot Test
- Testcontainers para teste de contexto com PostgreSQL real

API criada na etapa 1:

- `POST /orders`
- `GET /orders/{id}`
- Controller propositalmente acoplado, com validacao, regra de negocio, pagamento, persistencia e montagem de response no mesmo lugar

## Requisitos

- Java 17+
- Docker

Nao e necessario ter Maven instalado globalmente. Use `./mvnw`.

## Executar localmente

Crie o arquivo `.env` a partir do exemplo, se ele ainda nao existir:

```bash
cp .env.example .env
```

Suba o PostgreSQL:

```bash
docker compose up -d
```

Inicie a aplicacao:

```bash
./mvnw spring-boot:run
```

Crie um pedido:

```bash
curl -X POST http://localhost:8080/orders \
  -H 'Content-Type: application/json' \
  -d '{
    "customerName": "Ada Lovelace",
    "customerEmail": "ada@example.com",
    "paymentMethod": "PIX",
    "items": [
      {
        "productName": "Curso SOLID",
        "quantity": 2,
        "unitPrice": 149.90
      }
    ]
  }'
```

Consulte um pedido:

```bash
curl http://localhost:8080/orders/1
```

Execute os testes:

```bash
./mvnw test
```

## Banco local

Configuracao padrao:

- Host: `localhost`
- Porta: `POSTGRES_PORT`
- Database: `POSTGRES_DB`
- Usuario: `POSTGRES_USER`
- Senha: `POSTGRES_PASSWORD`
