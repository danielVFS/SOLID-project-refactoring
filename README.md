# Workshop SOLID com Spring Boot

Projeto didatico para demonstrar a evolucao de uma API Spring Boot inicialmente acoplada ate uma estrutura orientada por SOLID e arquitetura hexagonal.

## Etapa atual

Este reposititorio esta na **Etapa 0: Bootstrap do projeto**.

Base tecnica criada:

- Spring Boot 4.1.0 com Java 17
- Spring Web MVC
- Spring Data JPA
- Bean Validation
- PostgreSQL
- Docker Compose
- JUnit, Mockito e Spring Boot Test
- Testcontainers para teste de contexto com PostgreSQL real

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
