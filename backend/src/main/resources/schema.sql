-- Alternative SQL schema (Liquibase is the primary migration tool)
-- This file can be used for manual database setup if needed

CREATE TABLE IF NOT EXISTS documents (
    id BIGSERIAL PRIMARY KEY,
    filename VARCHAR(255) NOT NULL,
    size BIGINT NOT NULL,
    mime_type VARCHAR(100) NOT NULL,
    text_hash VARCHAR(64) NOT NULL UNIQUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_text_hash ON documents(text_hash);
CREATE INDEX IF NOT EXISTS idx_created_at ON documents(created_at);



