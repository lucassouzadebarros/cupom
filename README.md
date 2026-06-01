# API de Cupons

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

- A regra de negócio fica na entidade `Cupom`, principalmente criação, sanitização, validação de desconto, validação de expiração e exclusão lógica.
- DTOs são separados da entidade para evitar exposição direta do modelo de persistência.
- A exclusão lógica usa o campo `excluido` e filtro automático com Hibernate `@SQLRestriction("excluido = false")`.
- `@SQLDelete` foi adicionado para proteger o comportamento caso algum fluxo use exclusão via repositório.
- A API possui tratamento global de exceções com `@RestControllerAdvice`.
- As respostas de erro seguem um formato padronizado com `dataHora`, `status`, `erro`, `mensagem`, `caminho` e `errosDeCampo`.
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
JDBC URL: jdbc:h2:mem:cupomdb
Usuário: sa
Senha:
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
POST /cupons
Content-Type: application/json
```

```json
{
  "codigo": "AB-12@C3",
  "valorDesconto": 15.5,
  "dataExpiracao": "2026-12-31"
}
```

### Listar cupons ativos

```http
GET /cupons
```

### Buscar cupom ativo por id

```http
GET /cupons/{id}
```

### Atualizar cupom ativo

```http
PUT /cupons/{id}
Content-Type: application/json
```

```json
{
  "codigo": "XY-98@Z7",
  "valorDesconto": 20,
  "dataExpiracao": "2026-12-31"
}
```

### Excluir cupom

```http
DELETE /cupons/{id}
```

A exclusão é lógica. O registro permanece no banco com `excluido = true` e deixa de aparecer nas consultas.

## Exemplo de resposta

```json
{
  "id": 1,
  "codigo": "AB12C3",
  "valorDesconto": 15.5,
  "dataExpiracao": "2026-12-31",
  "excluido": false,
  "criadoEm": "2026-06-01T12:00:00",
  "atualizadoEm": "2026-06-01T12:00:00"
}
```

## Exemplo de erro

```json
{
  "dataHora": "2026-06-01T15:00:00Z",
  "status": 400,
  "erro": "Bad Request",
  "mensagem": "Falha de validacao",
  "caminho": "/cupons",
  "errosDeCampo": [
    {
      "campo": "codigo",
      "mensagem": "codigo e obrigatorio"
    }
  ]
}
```

## Testes

Executar testes:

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
- Exclusão lógica com campo `excluido`.
- Filtro automático para esconder registros excluídos.
- DTO separado da entidade.
- `ExcecaoDeNegocio` e `ExcecaoRecursoNaoEncontrado`.
- `TratadorGlobalDeExcecoes`.
- Uso de `ResponseEntity`.
- Respostas de erro padronizadas.
- Bean Validation.
- Testes unitários de domínio.
- Testes de service com Mockito.
- Testes de integração com `@SpringBootTest`.
- Swagger em `/swagger-ui.html`.
- Dockerfile e docker-compose.
