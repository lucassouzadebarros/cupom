# Coupon API

API REST para gerenciamento de cupons de desconto, desenvolvida em Java 17 com Spring Boot.

## Tecnologias

- Java 17
- Spring Boot 3
- Spring Web
- Spring Data JPA
- Bean Validation
- H2 para execução local simples
- PostgreSQL via Docker Compose
- Springdoc OpenAPI/Swagger
- JUnit 5, Mockito, MockMvc e JaCoCo

## Decisões técnicas

- A regra de negócio fica na entidade `Coupon`, principalmente criação, sanitização, validação de desconto, validação de expiração e soft delete.
- DTOs são separados da entidade para evitar exposição direta do modelo de persistência.
- O soft delete usa o campo `deleted` e filtro automático com Hibernate `@SQLRestriction("deleted = false")`.
- `@SQLDelete` foi adicionado para proteger o comportamento caso algum fluxo use exclusão via repository.
- A API possui tratamento global de exceções com `@RestControllerAdvice`.
- As respostas de erro seguem um formato padronizado com `timestamp`, `status`, `error`, `message`, `path` e `fieldErrors`.
- O código dos cupons é sanitizado removendo caracteres não alfanuméricos e convertido para maiúsculas. Após a sanitização, deve conter exatamente 6 caracteres.
- O desconto aceita valores entre `0.01` e `100.00`.

## Como executar localmente

Requisito: Java 17 e Maven.

```bash
mvn spring-boot:run
```

A API ficará disponível em:

```text
http://localhost:8080
```

Swagger:

```text
http://localhost:8080/swagger-ui.html
```

Console H2:

```text
http://localhost:8080/h2-console
```

Dados padrão do H2:

```text
JDBC URL: jdbc:h2:mem:coupondb
User: sa
Password:
```

## Como executar com Docker

```bash
docker compose up --build
```

Esse comando sobe:

- API na porta `8080`
- PostgreSQL na porta `5432`

## Endpoints

### Criar cupom

```http
POST /coupons
Content-Type: application/json
```

```json
{
  "code": "AB-12@C3",
  "discountValue": 15.5,
  "expirationDate": "2026-12-31"
}
```

### Listar cupons ativos

```http
GET /coupons
```

### Buscar cupom ativo por id

```http
GET /coupons/{id}
```

### Atualizar cupom ativo

```http
PUT /coupons/{id}
Content-Type: application/json
```

```json
{
  "code": "XY-98@Z7",
  "discountValue": 20,
  "expirationDate": "2026-12-31"
}
```

### Excluir cupom

```http
DELETE /coupons/{id}
```

A exclusão é lógica. O registro permanece no banco com `deleted = true` e deixa de aparecer nas consultas.

## Testes

Executar testes:

```bash
mvn test
```

Gerar relatório de cobertura:

```bash
mvn test
```

Relatório JaCoCo:

```text
target/site/jacoco/index.html
```

## Cobertura dos critérios do desafio

- Estrutura em camadas: `controller`, `service`, `domain`, `repository`, `dto`, `exception` e `config`.
- Regras de negócio encapsuladas no domínio.
- Sanitização do código com regex.
- Garantia de 6 caracteres após sanitização.
- Validação de data de expiração.
- Validação de desconto.
- Soft delete com campo `deleted`.
- Filtro automático para esconder registros deletados.
- DTO separado da entidade.
- `BusinessException` e `ResourceNotFoundException`.
- `GlobalExceptionHandler`.
- Uso de `ResponseEntity`.
- Respostas de erro padronizadas.
- Bean Validation.
- Testes unitários de domínio.
- Testes de service com Mockito.
- Testes de integração com `@SpringBootTest`.
- Swagger em `/swagger-ui.html`.
- Dockerfile e docker-compose.
