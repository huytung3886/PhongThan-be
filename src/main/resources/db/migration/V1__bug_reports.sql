CREATE TABLE accounts (
    id            BIGSERIAL PRIMARY KEY,
    full_name     VARCHAR(150) NOT NULL,
    role          VARCHAR(20)  NOT NULL,
    phone         VARCHAR(10)  NOT NULL,
    email         VARCHAR(150) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT accounts_role_check CHECK (role IN ('ADMIN', 'MANAGER', 'CTV')),
    CONSTRAINT accounts_phone_unique UNIQUE (phone),
    CONSTRAINT accounts_email_unique UNIQUE (email)
);

CREATE TABLE refresh_tokens (
    id            BIGSERIAL PRIMARY KEY,
    account_id    BIGINT       NOT NULL REFERENCES accounts (id) ON DELETE CASCADE,
    token_hash    VARCHAR(64)  NOT NULL,
    expires_at    TIMESTAMPTZ  NOT NULL,
    revoked_at    TIMESTAMPTZ,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT refresh_tokens_hash_unique UNIQUE (token_hash)
);

CREATE TABLE bug_reports (
    id                          BIGSERIAL PRIMARY KEY,
    reporter_account_id         BIGINT       NOT NULL REFERENCES accounts (id),
    reporter_name               VARCHAR(150) NOT NULL,
    contact                     VARCHAR(150),
    character_name              VARCHAR(100),
    server                      VARCHAR(50),
    short_description           VARCHAR(255) NOT NULL,
    steps_to_reproduce          TEXT         NOT NULL,
    actual_result               TEXT,
    expected_result             TEXT,
    occurred_at                 DATE,
    media_link                  TEXT         NOT NULL,
    status                      VARCHAR(20)  NOT NULL DEFAULT 'CHUA_XU_LY',
    processed_at                TIMESTAMPTZ,
    processing_duration_seconds BIGINT,
    admin_note                  TEXT,
    note_updated_at             TIMESTAMPTZ,
    note_updated_by             BIGINT REFERENCES accounts (id) ON DELETE SET NULL,
    created_at                  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at                  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT bug_reports_status_check CHECK (status IN ('CHUA_XU_LY', 'DANG_XU_LY', 'DA_XU_LY'))
);

CREATE INDEX idx_bug_reports_status_created ON bug_reports (status, created_at DESC);
CREATE INDEX idx_bug_reports_reporter ON bug_reports (reporter_account_id);
