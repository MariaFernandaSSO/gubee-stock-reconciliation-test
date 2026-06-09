# DECISIONS.md

## 1. Interpretação do problema

O desafio consiste em manter um estoque de sellers integrados a marketplaces, onde múltiplas fontes podem alterar o saldo: vendas, cancelamentos, ajustes manuais, sincronismos e recomposições automáticas. O principal problema é que eventos podem chegar duplicados, fora de ordem ou simultaneamente, corrompendo o saldo se não houver proteção adequada.

A solução precisa de:
- Idempotência para evitar dupla aplicação.
- Rastreabilidade total para auditoria.
- Consistência sob concorrência.
- Isolamento entre contas e SKUs.

## 2. Fonte da verdade

O estoque atual é a fonte da verdade. Seu valor é calculado aplicando eventos na ordem em que chegam:

- STOCK_ADJUSTED — define o saldo absoluto. Exemplo: `available=10` define estoque em 10, ignorando o valor anterior.
- ORDER_CREATED — delta negativo (`debit`). Reduz o estoque.
- ORDER_CANCELLED— delta positivo (`credit`). Restitui o estoque.
- MARKETPLACE_STOCK_RESTORED — delta positivo (`credit`). Recomposição automática.
- STOCK_SYNC_SENT — apenas informativo. Não altera saldo.

STOCK_ADJUSTED é absoluto porque representa a intenção explícita do operador de definir o estoque para um valor específico. Os demais eventos são deltas porque representam movimentações a partir do saldo atual.

## 3. Idempotência

Implementada em duas camadas:

- Banco constraint `UNIQUE(event_id)` na tabela `stock_events`. Qualquer tentativa de inserir o mesmo `eventId` duas vezes lança exceção.
- Aplicação antes de processar, verifica se o `eventId` já existe no banco. Se existir, retorna `IGNORED` sem alterar nada.

Isso garante que mesmo se a mesma requisição chegar duas vezes (ex: retry do cliente), o efeito é neutro.

## 4. Duplicidade lógica

Dois eventos com `eventIds` diferentes podem representar a mesma operação de negócio. Exemplo: dois `ORDER_CANCELLED` para o mesmo pedido.

Como trata antes de processar um evento do tipo `ORDER_CANCELLED`, `ORDER_CREATED` ou `MARKETPLACE_STOCK_RESTORED`, busca por eventos já processados com a mesma chave de negócio `(accountId, sku, externalOrderId, marketplace, type)`. Se existir um `PROCESSED` com essa chave, o novo evento é salvo como `DUPLICATE_LOGICAL` e não altera o estoque.

Impacto: o cancelamento duplicado é registrado para auditoria, mas não estorna o estoque duas vezes.

## 5. Eventos fora de ordem

Problema: `ORDER_CANCELLED` pode chegar antes de `ORDER_CREATED` para o mesmo pedido.

Comportamento definido:
1. Se `ORDER_CANCELLED` chega sem um `ORDER_CREATED` correspondente, é salvo como `PENDING`.
2. Todo `STOCK_ADJUSTED` ou `ORDER_CREATED` processado dispara uma verificação: existem cancelamentos `PENDING` para este pedido? Se sim, reprocessa automaticamente.
3. Se o `ORDER_CREATED` nunca chegar, o cancelamento fica `PENDING` indefinidamente — visível em `GET /inconsistencies` para monitoramento.

Risco assumido: se o pedido nunca chegar, o cancelamento `PENDING` precisa de intervenção manual. Em produção, poderia ter um job de timeout para resolvê-los.

## 6. Concorrência

Dois eventos processando o mesmo SKU simultaneamente podem causar race conditions.

Solução adotada:
- Lock: `SELECT ... FOR UPDATE` no PostgreSQL via `@Lock(LockModeType.PESSIMISTIC_WRITE)`. A transação que primeiro adquirir o lock trava a linha do estoque; as demais esperam.
- Constraint no banco:  `CHECK (available >= 0)` como segurança extra, impedindo estoque negativo mesmo se algo passar pelo lock.
- Transação: todo o processamento de um evento ocorre dentro de `@Transactional`.

Testado com 10 threads simultâneas contra o mesmo SKU: exatamente 5 processam e 5 são marcadas como `INCONSISTENT` por falta de estoque.

## 7. Multi-account

O estoque é isolado por `(accountId, sku)`. O estoque de `account-001 / ABC-123` nunca afeta `account-002 / ABC-123`.

Implementado via:
- Chave composta `UNIQUE (account_id, sku)` na tabela `stocks`
- Todas as queries filtram por `accountId`
- A chave do Kafka é `accountId:sku`, garantindo que eventos de contas diferentes vão para partições diferentes

## 8. Marketplace específico

Decisão: estoque **global** por `accountId + sku`, não separado por marketplace.

Justificativa: o recurso crítico é o estoque físico do seller, que é único independentemente de onde a venda ocorreu. Separar por marketplace exigiria particionar o estoque físico, o que não reflete a realidade do negócio (o seller tem X unidades no total, não X por marketplace). O `marketplace` é armazenado nos eventos e no histórico para rastreabilidade, mas não segmenta o saldo.

Trade-off: não é possível saber quanto estoque está alocado em cada marketplace individualmente. Em produção, isso poderia ser complementado com uma visão agregada por marketplace no histórico.

## 9. Múltiplas instâncias

A aplicação escala horizontalmente sem problemas porque:

- Lock é no banco: `SELECT FOR UPDATE` é gerenciado pelo PostgreSQL, que coordena o acesso entre instâncias.
- Kafka:  consumidores do mesmo `group-id` distribuem as partições automaticamente entre as instâncias.
- Idempotência: a constraint `UNIQUE(event_id)` garante que mesmo se duas instâncias receberem o mesmo evento, apenas uma será processada.

## 10. Justificativa das tecnologias

| Tecnologia | Motivo |
|------------|--------|
| **PostgreSQL** | ACID transactions, `SELECT FOR UPDATE`, constraints `CHECK` e `UNIQUE`. Banco relacional é a escolha natural para dados financeiramente sensíveis. |
| **Kafka** | Ordenação por partição (chave `accountId:sku`), retenção para replay, escalabilidade horizontal e integridade com `idempotence=true` + `acks=all`. |
| **Spring Boot** | Produtividade com Spring Data JPA, Kafka, Validation, Testcontainers — tudo integrado. |
| **Arquitetura hexagonal** | Separa regra de negócio (domínio) de tecnologia (infraestrutura). É possível trocar banco, mensageria ou框架 sem modificar regras. |

## 11. Trade-offs e simplificações

- **Estoque global por `accountId + sku`** — não separado por marketplace (justificado acima).
- **Sem dead letter queue no Kafka** — em produção, usaria `DeadLetterPublishingRecoverer` para eventos que falham após N tentativas.
- **Cancelamento `PENDING` eterno** — sem job de timeout para resolver pendências antigas. Monitorável via `GET /inconsistencies`.
- **Histórico sem paginação** — aceitável para volumes atuais. Em produção, implementaria paginação por cursor.
- **Sem cache distribuído** — todo acesso ao estoque vai ao banco. Redis poderia ser adicionado para leituras frequentes.
- **Sem autenticação/rate limiting** — aceitável para desafio técnico, mas essencial em produção.
- **Reprocessamento recursivo** — o reprocessamento de cancelamentos pendentes usa recursão dentro da transação. Para poucos pendentes é seguro; com muitos, poderia causar stack overflow.

## 12. O que faria diferente em produção

- Mais partições no Kafka para maior paralelismo.
- Schema Registry + Avro para versionamento de contrato.
- Redis para cache de estoque e reduzir carga no banco.
- Dead Letter Queue para eventos que falham após N retries.
- Paginação com cursor para histórico e inconsistências.
- Circuit breaker (Resilience4j) para isolar falhas do Kafka ou banco.
- Rate limiting por conta para evitar abuso.
- Job schedulado/Cron para resolver cancelamentos `PENDING` automaticamente.
- Prometheus + Grafana para métricas de latência, taxa de processamento, pendências.
- Autenticação OAuth2/JWT para segurança mínima ao expor APIs.
