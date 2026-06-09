CREATE TABLE stock_history (
    id              BIGSERIAL PRIMARY KEY,
    account_id      VARCHAR(100) NOT NULL,
    sku             VARCHAR(100) NOT NULL,
    event_id        VARCHAR(100) NOT NULL,
    event_type      VARCHAR(50)  NOT NULL,
    marketplace     VARCHAR(100),
    external_order_id VARCHAR(100),
    delta           INTEGER      NOT NULL,
    balance_before  INTEGER      NOT NULL,
    balance_after   INTEGER      NOT NULL,
    occurred_at     TIMESTAMP    NOT NULL,
    created_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    description     TEXT
);

CREATE INDEX idx_history_account_sku ON stock_history (account_id, sku);
CREATE INDEX idx_history_occurred_at ON stock_history (account_id, sku, occurred_at DESC);

