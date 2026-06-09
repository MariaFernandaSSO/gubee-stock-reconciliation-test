CREATE TABLE stocks (
    id              BIGSERIAL PRIMARY KEY,
    account_id      VARCHAR(100) NOT NULL,
    sku             VARCHAR(100) NOT NULL,
    available       INTEGER      NOT NULL DEFAULT 0,
    version         BIGINT       NOT NULL DEFAULT 0,
    last_updated_at TIMESTAMP    NOT NULL DEFAULT NOW(),
    last_event_id   VARCHAR(100),

    CONSTRAINT uq_account_sku UNIQUE (account_id, sku),
    CONSTRAINT chk_available_non_negative CHECK (available >= 0)
);

CREATE INDEX idx_stocks_account_sku ON stocks (account_id, sku);

