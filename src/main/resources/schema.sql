CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE IF NOT EXISTS merchants (
    id                 UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    business_name      VARCHAR(255) NOT NULL,
    email              VARCHAR(255) NOT NULL UNIQUE,
    settlement_account VARCHAR(50)  NOT NULL,
    status             VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE'
                         CHECK (status IN ('ACTIVE','SUSPENDED')),
    created_at         TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at         TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS settlement_batches (
    id                UUID          PRIMARY KEY DEFAULT gen_random_uuid(),
    merchant_id       UUID          NOT NULL REFERENCES merchants(id),
    batch_ref         VARCHAR(100)  NOT NULL UNIQUE,
    total_amount      NUMERIC(15,2) NOT NULL,
    total_fee         NUMERIC(15,2) NOT NULL,
    gross_amount      NUMERIC(15,2) NOT NULL,
    transaction_count INT           NOT NULL,
    status            VARCHAR(20)   NOT NULL DEFAULT 'PROCESSED',
    created_at        TIMESTAMP     NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS transactions (
    id                   UUID          PRIMARY KEY DEFAULT gen_random_uuid(),
    merchant_id          UUID          NOT NULL REFERENCES merchants(id),
    merchant_ref         VARCHAR(100)  NOT NULL,
    internal_ref         VARCHAR(100)  NOT NULL UNIQUE,
    amount               NUMERIC(15,2) NOT NULL CHECK (amount > 0),
    fee                  NUMERIC(15,2) NOT NULL DEFAULT 0 CHECK (fee >= 0),
    settlement_amount    NUMERIC(15,2) NOT NULL,
    currency             VARCHAR(3)    NOT NULL DEFAULT 'NGN',
    status               VARCHAR(20)   NOT NULL DEFAULT 'INITIATED'
                           CHECK (status IN ('INITIATED','SUCCESS','FAILED')),
    settlement_batch_id  UUID          REFERENCES settlement_batches(id),
    created_at           TIMESTAMP     NOT NULL DEFAULT NOW(),
    updated_at           TIMESTAMP     NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_merchant_ref_per_merchant UNIQUE (merchant_id, merchant_ref)
);
