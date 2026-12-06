--liquibase formatted sql

--changeset illya:001-create-schema
CREATE SCHEMA IF NOT EXISTS "ACC_GEN_FILES";

--changeset illya:002-create-temp-generate-account-table
CREATE TABLE IF NOT EXISTS "ACC_GEN_FILES".temp_generate_account
(
    account VARCHAR(32) NOT NULL
);

--changeset illya:003-create-generate-account-table
CREATE TABLE IF NOT EXISTS "ACC_GEN_FILES".generate_account
(
    id                     BIGSERIAL PRIMARY KEY,
    account                VARCHAR(32) NOT NULL UNIQUE,
    is_register_dispatcher BOOLEAN     NOT NULL DEFAULT false,
    batch_uuid             UUID NULL,
    created_at             TIMESTAMP   NOT NULL DEFAULT now(),
    updated_at             TIMESTAMP   NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_generate_account_unregistered
    ON "ACC_GEN_FILES".generate_account (is_register_dispatcher) WHERE is_register_dispatcher = false;

--changeset illya:004-create-transaction-dispatcher-table
CREATE TABLE IF NOT EXISTS "ACC_GEN_FILES".transaction_dispatcher
(
    id               BIGSERIAL PRIMARY KEY,
    batch_uuid       UUID        NOT NULL UNIQUE,
    status           VARCHAR(20) NOT NULL,
    request_payload  TEXT NULL,
    response_payload TEXT NULL,
    http_status      INTEGER NULL,
    accounts_count   INTEGER     NOT NULL DEFAULT 0,
    created_at       TIMESTAMP   NOT NULL DEFAULT now(),
    updated_at       TIMESTAMP   NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_dispatcher_batch_log_status
    ON "ACC_GEN_FILES".transaction_dispatcher (status);