# Gubee Stock Reconciliation

Um serviço Spring Boot para reconciliação de estoque com integração a marketplaces. Recebe eventos de pedidos e estoque, mantém uma visão confiável do saldo atual, permite auditoria completa e trata casos complexos como idempotência, duplicidade lógica, eventos fora de ordem e concorrência.

## Tecnologias Utilizadas

| Camada | Tecnologia | Versão |
|--------|-----------|--------|
| Linguagem | Java | 17 |
| Framework | Spring Boot | 3.3.0 |
| Banco de Dados | PostgreSQL | 15 |
| Mensageria | Apache Kafka | 3.x (7.5.0) |
| Migração DB | Flyway | Latest (Spring Boot BOM) |
| ORM | Hibernate / JPA | Latest |
| Testes | JUnit 5 + Testcontainers | 1.19.3 |
| API Docs | SpringDoc OpenAPI 2.x | 2.1.0 |
| Logging | Logback + Logstash Encoder | 7.4 |
| Build | Maven | 3.9+ |
| Containerização | Docker | Latest |

## Como Rodar

### Pré-requisitos

- Docker e Docker Compose instalados
- Maven 3.9+ (ou via wrapper)
- Java 21+

### Montar e Rodar a Aplicação

```bash
# 1. Clone ou navegue até a pasta do projeto
cd gubee-stock-reconciliation-test

# 2. Suba os containers (PostgreSQL, Zookeeper, Kafka, Aplicação)
docker-compose up -d

# 3. Aguarde a aplicação iniciar (cerca de 30-60 segundos)
# Verifique o log via:
docker-compose logs -f app

# 4. A aplicação estará disponível em http://localhost:8080
# Swagger UI: http://localhost:8080/swagger-ui.html
```

### Parar a Aplicação

```bash
docker-compose down
```

### Rodar os Testes Localmente (sem containers)

```bash
# Os testes usam Testcontainers, então Docker ainda é necessário
mvn test
```

### Build Manual (sem Docker Compose)

```bash
# 1. Compile
mvn clean compile

# 2. Rode os testes
mvn test

# 3. Crie o JAR
mvn clean package

# 4. Execute (requer PostgreSQL e Kafka rodando externamente)
java -jar target/gubee-stock-reconciliation-1.0.0.jar
```

## Endpoints Disponibilizados

### 1. Receber Evento

**POST** `/events`

Recebe um evento de estoque ou pedido e o processa.

**Request:**
```json
{
  "eventId": "evt-001",
  "type": "ORDER_CREATED",
  "occurredAt": "2026-05-28T10:00:00Z",
  "accountId": "account-001",
  "sku": "ABC-123",
  "marketplace": "MERCADO_LIVRE",
  "externalOrderId": "ML-123456",
  "quantity": 2
}
```

**Response (200 OK):**
```json
{
  "eventId": "evt-001",
  "status": "PROCESSED",
  "message": "Order created, stock debited",
  "processedAt": "2026-05-28T10:00:01Z"
}
```

### 2. Consultar Estoque Atual

**GET** `/stocks/{accountId}/{sku}`

Retorna o saldo atual de um SKU para uma conta.

**Example:**
```bash
curl http://localhost:8080/stocks/account-001/ABC-123
```

**Response (200 OK):**
```json
{
  "accountId": "account-001",
  "sku": "ABC-123",
  "available": 8,
  "lastUpdatedAt": "2026-05-28T10:00:01Z",
  "lastEventId": "evt-001"
}
```

**Response (404 Not Found):** se não existir.

### 3. Consultar Histórico

**GET** `/stocks/{accountId}/{sku}/history`

Retorna o histórico de alterações do estoque.

**Response (200 OK):**
```json
[
  {
    "eventId": "evt-001",
    "eventType": "ORDER_CREATED",
    "marketplace": "MERCADO_LIVRE",
    "externalOrderId": "ML-123456",
    "delta": -2,
    "balanceBefore": 10,
    "balanceAfter": 8,
    "occurredAt": "2026-05-28T10:00:00Z",
    "description": "Order created: ML-123456"
  }
]
```

### 4. Consultar Eventos por Status

**GET** `/events?status=PENDING`

Lista eventos com um status específico (PENDING, INCONSISTENT, DUPLICATE_LOGICAL, etc).

**Response (200 OK):**
```json
[
  {
    "eventId": "evt-cancel-123",
    "type": "ORDER_CANCELLED",
    "status": "PENDING",
    "accountId": "account-001",
    "sku": "ABC-123",
    "marketplace": "MERCADO_LIVRE",
    "externalOrderId": "ML-999",
    "occurredAt": "2026-05-28T10:05:00Z",
    "notes": "Order cancelled without corresponding order created"
  }
]
```

### 5. Consultar Inconsistências

**GET** `/events/inconsistencies`

Retorna eventos com status PENDING ou INCONSISTENT.

**Response (200 OK):** lista de InconsistencyResponse (mesma estrutura acima).

## Tipos de Eventos Suportados

### ORDER_CREATED
Cria um pedido e debita do estoque.
```json
{
  "eventId": "string (obrigatório)",
  "type": "ORDER_CREATED",
  "occurredAt": "timestamp (obrigatório)",
  "accountId": "string (obrigatório)",
  "sku": "string (obrigatório)",
  "marketplace": "string (obrigatório para ORDER)",
  "externalOrderId": "string (obrigatório)",
  "quantity": "number (obrigatório)"
}
```

### ORDER_CANCELLED
Cancela um pedido e credita o estoque.
```json
{
  "eventId": "string",
  "type": "ORDER_CANCELLED",
  "occurredAt": "timestamp",
  "accountId": "string",
  "sku": "string",
  "marketplace": "string",
  "externalOrderId": "string",
  "quantity": "number"
}
```

### STOCK_ADJUSTED
Ajusta o estoque para um valor absoluto.
```json
{
  "eventId": "string",
  "type": "STOCK_ADJUSTED",
  "occurredAt": "timestamp",
  "accountId": "string",
  "sku": "string",
  "available": "number (obrigatório)",
  "reason": "string (opcional)"
}
```

### STOCK_SYNC_SENT
Registra envio de sincronismo (informativo).
```json
{
  "eventId": "string",
  "type": "STOCK_SYNC_SENT",
  "occurredAt": "timestamp",
  "accountId": "string",
  "sku": "string",
  "marketplace": "string",
  "quantitySent": "number"
}
```

### MARKETPLACE_STOCK_RESTORED
Marketplace restitui estoque automaticamente.
```json
{
  "eventId": "string",
  "type": "MARKETPLACE_STOCK_RESTORED",
  "occurredAt": "timestamp",
  "accountId": "string",
  "sku": "string",
  "marketplace": "string",
  "externalOrderId": "string",
  "quantity": "number"
}
```

## Status de Processamento

Cada evento retorna um dos seguintes status:

- **PROCESSED**: Evento processado com sucesso
- **IGNORED**: Evento já foi processado (idempotência)
- **PENDING**: Evento aguardando reprocessamento (ex: cancelamento antes do pedido)
- **INCONSISTENT**: Erro lógico (ex: estoque insuficiente)
- **DUPLICATE_LOGICAL**: Operação de negócio duplicada

## Exemplos de Uso

### Exemplo 1: Criar estoque inicial

```bash
curl -X POST http://localhost:8080/events \
  -H "Content-Type: application/json" \
  -d '{
    "eventId": "evt-001",
    "type": "STOCK_ADJUSTED",
    "occurredAt": "2026-05-28T10:00:00Z",
    "accountId": "account-001",
    "sku": "PHONE-X500",
    "available": 100,
    "reason": "Initial stock"
  }'
```

### Exemplo 2: Criar pedido

```bash
curl -X POST http://localhost:8080/events \
  -H "Content-Type: application/json" \
  -d '{
    "eventId": "evt-002",
    "type": "ORDER_CREATED",
    "occurredAt": "2026-05-28T10:05:00Z",
    "accountId": "account-001",
    "sku": "PHONE-X500",
    "marketplace": "AMAZON",
    "externalOrderId": "AMZ-123456789",
    "quantity": 5
  }'
```

### Exemplo 3: Consultar saldo

```bash
curl http://localhost:8080/stocks/account-001/PHONE-X500
```

### Exemplo 4: Consultar histórico

```bash
curl http://localhost:8080/stocks/account-001/PHONE-X500/history
```

### Exemplo 5: Listar inconsistências

```bash
curl http://localhost:8080/events/inconsistencies
```

## Limitações Conhecidas

1. **Sem Paginação**: O histórico e inconsistências são retornados sem paginação. Para volumes muito altos, há risco de timeout.

2. **Sem Circuit Breaker**: Falhas em dependências externas não são isoladas com Circuit Breaker.

3. **Sem Rate Limiting**: Não há throttling por conta ou IP.

4. **One Kafka Instance**: O Docker Compose levanta apenas 1 broker Kafka e 1 replica (ideal para desenvolvimento).

5. **Sem Alertas Proativos**: Inconsistências precisam ser consultadas por polling.

6. **MDC Logging**: MDC é limpo após cada chamada, logo logs não preservam contexto entre requisições async.

## Documentação de Decisões Técnicas

Veja `DECISIONS.md` para detalhamento das decisões arquiteturais, trade-offs e limitações.

## Estrutura do Projeto

```
gubee-stock-reconciliation/
├── src/
│   ├── main/
│   │   ├── java/com/gubee/stockreconciliation/
│   │   │   ├── GubeeStockReconciliationApplication.java
│   │   │   ├── domain/
│   │   │   │   ├── model/
│   │   │   │   ├── port/
│   │   │   │   └── exception/
│   │   │   ├── application/
│   │   │   │   └── service/
│   │   │   └── infrastructure/
│   │   │       ├── web/
│   │   │       ├── kafka/
│   │   │       ├── persistence/
│   │   │       └── config/
│   │   └── resources/
│   │       ├── application.yml
│   │       └── db/migration/
│   └── test/
│       └── java/com/gubee/stockreconciliation/
│           ├── domain/
│           └── infrastructure/
├── pom.xml
├── docker-compose.yml
├── Dockerfile
├── README.md
├── DECISIONS.md
└── .gitignore
```

## Próximos Passos / Melhorias Futuras

1. ✅ Implementação completa dos 8 cenários
2. ⏳ Adicionar métricas Prometheus/Grafana
3. ⏳ Schema Registry Avro para Kafka
4. ⏳ Paginação de histórico
5. ⏳ Circuit breaker com Resilience4j
6. ⏳ Redis para distribuído caching e locks
7. ⏳ Observabilidade com OpenTelemetry
8. ⏳ Validações async de pedidos

---


