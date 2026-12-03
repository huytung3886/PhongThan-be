-- Schema quản lý nhà trọ — bám tài liệu nghiệp vụ v1.0
-- Database: motel

CREATE EXTENSION IF NOT EXISTS btree_gist;
CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- ========== NGƯỜI DÙNG ==========
CREATE TABLE IF NOT EXISTS users (
    id              BIGSERIAL PRIMARY KEY,
    username        VARCHAR(50)  NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,
    full_name       VARCHAR(150) NOT NULL,
    email           VARCHAR(150),
    phone           VARCHAR(20),
    role            VARCHAR(20)  NOT NULL CHECK (role IN ('OWNER', 'MANAGER', 'STAFF')),
    is_active       BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    deleted_at      TIMESTAMPTZ
);

COMMENT ON COLUMN users.password_hash IS 'BCrypt hash. Tài khoản mẫu dùng mật khẩu 123456';

-- ========== NHÀ TRỌ ==========
CREATE TABLE IF NOT EXISTS properties (
    id              BIGSERIAL PRIMARY KEY,
    owner_id        BIGINT       NOT NULL REFERENCES users (id),
    name            VARCHAR(200) NOT NULL,
    address         TEXT         NOT NULL,
    description     TEXT,
    floor_count     INTEGER,
    status          VARCHAR(30)  NOT NULL DEFAULT 'ACTIVE'
                    CHECK (status IN ('ACTIVE', 'INACTIVE', 'UNDER_MAINTENANCE')),
    rental_type     VARCHAR(20)  NOT NULL DEFAULT 'BY_ROOM'
                    CHECK (rental_type IN ('BY_ROOM', 'WHOLE_HOUSE', 'BOTH')),
    whole_house_price    NUMERIC(14, 2),
    whole_house_deposit  NUMERIC(14, 2) DEFAULT 0,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    deleted_at      TIMESTAMPTZ
);

CREATE TABLE IF NOT EXISTS property_staff (
    id              BIGSERIAL PRIMARY KEY,
    property_id     BIGINT NOT NULL REFERENCES properties (id),
    user_id         BIGINT NOT NULL REFERENCES users (id),
    UNIQUE (property_id, user_id)
);

-- ========== PHÒNG ==========
CREATE TABLE IF NOT EXISTS rooms (
    id              BIGSERIAL PRIMARY KEY,
    property_id     BIGINT         NOT NULL REFERENCES properties (id),
    room_number     VARCHAR(20)    NOT NULL,
    floor           INTEGER,
    area_m2         NUMERIC(10, 2),
    capacity        INTEGER        NOT NULL CHECK (capacity > 0),
    base_price      NUMERIC(14, 2) NOT NULL CHECK (base_price >= 0),
    deposit_amount  NUMERIC(14, 2) NOT NULL DEFAULT 0 CHECK (deposit_amount >= 0),
    amenities       TEXT,
    status          VARCHAR(20)    NOT NULL DEFAULT 'AVAILABLE'
                    CHECK (status IN ('AVAILABLE', 'RESERVED', 'OCCUPIED', 'MAINTENANCE', 'INACTIVE')),
    version         BIGINT         NOT NULL DEFAULT 0,
    created_at      TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    deleted_at      TIMESTAMPTZ,
    UNIQUE (property_id, room_number)
);

CREATE TABLE IF NOT EXISTS room_price_histories (
    id              BIGSERIAL PRIMARY KEY,
    room_id         BIGINT         NOT NULL REFERENCES rooms (id),
    price           NUMERIC(14, 2) NOT NULL CHECK (price >= 0),
    effective_from  DATE           NOT NULL,
    effective_to    DATE,
    note            TEXT,
    created_at      TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    CHECK (effective_to IS NULL OR effective_from <= effective_to)
);

-- ========== KHÁCH THUÊ ==========
CREATE TABLE IF NOT EXISTS tenants (
    id                        BIGSERIAL PRIMARY KEY,
    full_name                 VARCHAR(150) NOT NULL,
    phone                     VARCHAR(20)  NOT NULL,
    email                     VARCHAR(150),
    date_of_birth             DATE,
    gender                    VARCHAR(10) CHECK (gender IN ('MALE', 'FEMALE', 'OTHER')),
    identity_number           VARCHAR(30) UNIQUE,
    address                   TEXT,
    emergency_contact_name    VARCHAR(150),
    emergency_contact_phone   VARCHAR(20),
    created_at                TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at                TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    deleted_at                TIMESTAMPTZ
);

-- ========== HỢP ĐỒNG ==========
CREATE TABLE IF NOT EXISTS contracts (
    id                    BIGSERIAL PRIMARY KEY,
    contract_code         VARCHAR(50)    NOT NULL UNIQUE,
    contract_type         VARCHAR(20)    NOT NULL DEFAULT 'ROOM'
                          CHECK (contract_type IN ('ROOM', 'WHOLE_HOUSE')),
    property_id           BIGINT         NOT NULL REFERENCES properties (id),
    room_id               BIGINT REFERENCES rooms (id),
    start_date            DATE           NOT NULL,
    end_date              DATE           NOT NULL,
    rent_amount           NUMERIC(14, 2) NOT NULL CHECK (rent_amount >= 0),
    deposit_amount        NUMERIC(14, 2) NOT NULL DEFAULT 0 CHECK (deposit_amount >= 0),
    payment_cycle         VARCHAR(20)    NOT NULL DEFAULT 'MONTHLY'
                          CHECK (payment_cycle IN ('MONTHLY', 'QUARTERLY', 'YEARLY')),
    due_day               INTEGER        NOT NULL DEFAULT 5 CHECK (due_day BETWEEN 1 AND 28),
    status                VARCHAR(20)    NOT NULL DEFAULT 'DRAFT'
                          CHECK (status IN ('DRAFT', 'PENDING', 'ACTIVE', 'EXPIRED', 'TERMINATED', 'CANCELLED')),
    note                  TEXT,
    previous_contract_id  BIGINT REFERENCES contracts (id),
    created_at            TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    updated_at            TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    deleted_at            TIMESTAMPTZ,
    CHECK (start_date <= end_date),
    CHECK (
        (contract_type = 'ROOM' AND room_id IS NOT NULL)
        OR (contract_type = 'WHOLE_HOUSE' AND room_id IS NULL)
    )
);

-- Một phòng không được có hai hợp đồng ACTIVE chồng lấn thời gian
ALTER TABLE contracts DROP CONSTRAINT IF EXISTS contracts_no_overlap_active;
ALTER TABLE contracts
    ADD CONSTRAINT contracts_no_overlap_active
    EXCLUDE USING gist (
        room_id WITH =,
        daterange(start_date, end_date, '[]') WITH &&
    )
    WHERE (status = 'ACTIVE' AND deleted_at IS NULL);

-- Nâng cấp DB đã tạo trước đó: cho thuê nguyên căn
ALTER TABLE properties ADD COLUMN IF NOT EXISTS rental_type VARCHAR(20);
UPDATE properties SET rental_type = 'BY_ROOM' WHERE rental_type IS NULL;
ALTER TABLE properties ALTER COLUMN rental_type SET DEFAULT 'BY_ROOM';
ALTER TABLE properties ALTER COLUMN rental_type SET NOT NULL;
ALTER TABLE properties ADD COLUMN IF NOT EXISTS whole_house_price NUMERIC(14, 2);
ALTER TABLE properties ADD COLUMN IF NOT EXISTS whole_house_deposit NUMERIC(14, 2) DEFAULT 0;

ALTER TABLE contracts ADD COLUMN IF NOT EXISTS contract_type VARCHAR(20);
UPDATE contracts SET contract_type = 'ROOM' WHERE contract_type IS NULL;
ALTER TABLE contracts ALTER COLUMN contract_type SET DEFAULT 'ROOM';
ALTER TABLE contracts ALTER COLUMN contract_type SET NOT NULL;
ALTER TABLE contracts ADD COLUMN IF NOT EXISTS property_id BIGINT;
UPDATE contracts c
SET property_id = r.property_id
FROM rooms r
WHERE c.room_id = r.id AND c.property_id IS NULL;
ALTER TABLE contracts ALTER COLUMN room_id DROP NOT NULL;

ALTER TABLE contracts DROP CONSTRAINT IF EXISTS contracts_no_overlap_whole_house;
ALTER TABLE contracts
    ADD CONSTRAINT contracts_no_overlap_whole_house
    EXCLUDE USING gist (
        property_id WITH =,
        daterange(start_date, end_date, '[]') WITH &&
    )
    WHERE (status IN ('ACTIVE', 'PENDING') AND contract_type = 'WHOLE_HOUSE' AND deleted_at IS NULL);

CREATE TABLE IF NOT EXISTS contract_rooms (
    id              BIGSERIAL PRIMARY KEY,
    contract_id     BIGINT NOT NULL REFERENCES contracts (id),
    room_id         BIGINT NOT NULL REFERENCES rooms (id),
    UNIQUE (contract_id, room_id)
);

CREATE TABLE IF NOT EXISTS contract_tenants (
    id              BIGSERIAL PRIMARY KEY,
    contract_id     BIGINT  NOT NULL REFERENCES contracts (id),
    tenant_id       BIGINT  NOT NULL REFERENCES tenants (id),
    is_primary      BOOLEAN NOT NULL DEFAULT FALSE,
    move_in_date    DATE,
    move_out_date   DATE,
    UNIQUE (contract_id, tenant_id)
);

CREATE TABLE IF NOT EXISTS deposit_transactions (
    id              BIGSERIAL PRIMARY KEY,
    contract_id     BIGINT         NOT NULL REFERENCES contracts (id),
    type            VARCHAR(20)    NOT NULL CHECK (type IN ('COLLECT', 'REFUND', 'DEDUCT')),
    amount          NUMERIC(14, 2) NOT NULL CHECK (amount > 0),
    reason          TEXT,
    created_by      BIGINT REFERENCES users (id),
    created_at      TIMESTAMPTZ    NOT NULL DEFAULT NOW()
);

-- ========== ĐIỆN NƯỚC ==========
CREATE TABLE IF NOT EXISTS meters (
    id              BIGSERIAL PRIMARY KEY,
    room_id         BIGINT         NOT NULL REFERENCES rooms (id),
    meter_type      VARCHAR(20)    NOT NULL CHECK (meter_type IN ('ELECTRICITY', 'WATER')),
    meter_code      VARCHAR(50),
    unit            VARCHAR(10)    NOT NULL,
    unit_price      NUMERIC(14, 2) NOT NULL CHECK (unit_price >= 0),
    is_active       BOOLEAN        NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ    NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS meter_readings (
    id              BIGSERIAL PRIMARY KEY,
    meter_id        BIGINT         NOT NULL REFERENCES meters (id),
    reading_value   NUMERIC(14, 3) NOT NULL CHECK (reading_value >= 0),
    reading_date    DATE           NOT NULL,
    is_reset        BOOLEAN        NOT NULL DEFAULT FALSE,
    recorded_by     BIGINT REFERENCES users (id),
    note            TEXT,
    version         BIGINT         NOT NULL DEFAULT 0,
    created_at      TIMESTAMPTZ    NOT NULL DEFAULT NOW()
);

-- ========== DỊCH VỤ / PHỤ PHÍ ==========
CREATE TABLE IF NOT EXISTS services (
    id              BIGSERIAL PRIMARY KEY,
    property_id     BIGINT         NOT NULL REFERENCES properties (id),
    code            VARCHAR(50)    NOT NULL,
    name            VARCHAR(150)   NOT NULL,
    billing_type    VARCHAR(20)    NOT NULL
                    CHECK (billing_type IN ('FIXED', 'PER_PERSON', 'PER_UNIT', 'METER')),
    unit_price      NUMERIC(14, 2) NOT NULL CHECK (unit_price >= 0),
    is_active       BOOLEAN        NOT NULL DEFAULT TRUE,
    UNIQUE (property_id, code)
);

CREATE TABLE IF NOT EXISTS contract_services (
    id              BIGSERIAL PRIMARY KEY,
    contract_id     BIGINT         NOT NULL REFERENCES contracts (id),
    service_id      BIGINT         NOT NULL REFERENCES services (id),
    quantity        NUMERIC(10, 2) NOT NULL DEFAULT 1 CHECK (quantity > 0),
    UNIQUE (contract_id, service_id)
);

-- ========== HÓA ĐƠN / THANH TOÁN ==========
CREATE TABLE IF NOT EXISTS invoices (
    id                  BIGSERIAL PRIMARY KEY,
    invoice_code        VARCHAR(50)    NOT NULL UNIQUE,
    contract_id         BIGINT         NOT NULL REFERENCES contracts (id),
    room_id             BIGINT         NOT NULL REFERENCES rooms (id),
    period_start        DATE           NOT NULL,
    period_end          DATE           NOT NULL,
    issue_date          DATE,
    due_date            DATE           NOT NULL,
    total_amount        NUMERIC(14, 2) NOT NULL DEFAULT 0 CHECK (total_amount >= 0),
    paid_amount         NUMERIC(14, 2) NOT NULL DEFAULT 0 CHECK (paid_amount >= 0),
    status              VARCHAR(20)    NOT NULL DEFAULT 'DRAFT'
                        CHECK (status IN ('DRAFT', 'ISSUED', 'PARTIALLY_PAID', 'PAID', 'OVERDUE', 'VOID')),
    idempotency_key     VARCHAR(100) UNIQUE,
    parent_invoice_id   BIGINT REFERENCES invoices (id),
    note                TEXT,
    created_at          TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    deleted_at          TIMESTAMPTZ,
    CHECK (period_start <= period_end)
);

CREATE TABLE IF NOT EXISTS invoice_items (
    id              BIGSERIAL PRIMARY KEY,
    invoice_id      BIGINT         NOT NULL REFERENCES invoices (id) ON DELETE CASCADE,
    item_type       VARCHAR(30)    NOT NULL
                    CHECK (item_type IN ('ROOM_RENT', 'ELECTRICITY', 'WATER', 'INTERNET', 'CLEANING', 'PARKING', 'MANAGEMENT', 'OTHER')),
    description     VARCHAR(255),
    quantity        NUMERIC(12, 3) NOT NULL DEFAULT 1 CHECK (quantity >= 0),
    unit_price      NUMERIC(14, 2) NOT NULL,
    amount          NUMERIC(14, 2) NOT NULL,
    service_id      BIGINT REFERENCES services (id)
);

CREATE TABLE IF NOT EXISTS payments (
    id              BIGSERIAL PRIMARY KEY,
    invoice_id      BIGINT         NOT NULL REFERENCES invoices (id),
    amount          NUMERIC(14, 2) NOT NULL CHECK (amount > 0),
    method          VARCHAR(20)    NOT NULL
                    CHECK (method IN ('CASH', 'BANK_TRANSFER', 'MOMO', 'VNPAY')),
    paid_at         TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    reference_code  VARCHAR(100),
    note            TEXT,
    created_by      BIGINT REFERENCES users (id),
    created_at      TIMESTAMPTZ    NOT NULL DEFAULT NOW()
);

-- ========== TÀI SẢN / BẢO TRÌ ==========
CREATE TABLE IF NOT EXISTS room_assets (
    id              BIGSERIAL PRIMARY KEY,
    room_id         BIGINT      NOT NULL REFERENCES rooms (id),
    name            VARCHAR(150) NOT NULL,
    quantity        INTEGER     NOT NULL DEFAULT 1 CHECK (quantity > 0),
    condition       VARCHAR(20) NOT NULL DEFAULT 'GOOD'
                    CHECK (condition IN ('NEW', 'GOOD', 'DAMAGED', 'BROKEN')),
    note            TEXT,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS maintenance_requests (
    id              BIGSERIAL PRIMARY KEY,
    room_id         BIGINT         NOT NULL REFERENCES rooms (id),
    asset_id        BIGINT REFERENCES room_assets (id),
    title           VARCHAR(200)   NOT NULL,
    description     TEXT,
    priority        VARCHAR(20)    NOT NULL DEFAULT 'MEDIUM'
                    CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH', 'URGENT')),
    status          VARCHAR(20)    NOT NULL DEFAULT 'OPEN'
                    CHECK (status IN ('OPEN', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED')),
    cost            NUMERIC(14, 2) DEFAULT 0 CHECK (cost >= 0),
    requested_by    BIGINT REFERENCES users (id),
    completed_at    TIMESTAMPTZ,
    created_at      TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ    NOT NULL DEFAULT NOW()
);

-- ========== TRẢ PHÒNG ==========
CREATE TABLE IF NOT EXISTS checkout_requests (
    id                    BIGSERIAL PRIMARY KEY,
    contract_id           BIGINT         NOT NULL REFERENCES contracts (id),
    requested_date        DATE           NOT NULL,
    checkout_date         DATE,
    electricity_reading   NUMERIC(14, 3),
    water_reading         NUMERIC(14, 3),
    remaining_charges     NUMERIC(14, 2) DEFAULT 0,
    damage_fee            NUMERIC(14, 2) DEFAULT 0,
    outstanding_debt      NUMERIC(14, 2) DEFAULT 0,
    deposit_refund        NUMERIC(14, 2) DEFAULT 0,
    status                VARCHAR(20)    NOT NULL DEFAULT 'REQUESTED'
                          CHECK (status IN ('REQUESTED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED')),
    note                  TEXT,
    created_at            TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    updated_at            TIMESTAMPTZ    NOT NULL DEFAULT NOW()
);

-- ========== AUDIT ==========
CREATE TABLE IF NOT EXISTS audit_logs (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT REFERENCES users (id),
    action          VARCHAR(50)  NOT NULL,
    entity_type     VARCHAR(50)  NOT NULL,
    entity_id       BIGINT,
    old_value       JSONB,
    new_value       JSONB,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

-- ========== INDEX ==========
CREATE INDEX IF NOT EXISTS idx_properties_owner ON properties (owner_id);
CREATE INDEX IF NOT EXISTS idx_rooms_property_status ON rooms (property_id, status);
CREATE INDEX IF NOT EXISTS idx_contracts_room_status ON contracts (room_id, status);
CREATE INDEX IF NOT EXISTS idx_contracts_property_type ON contracts (property_id, contract_type, status);
CREATE INDEX IF NOT EXISTS idx_contract_tenants_tenant ON contract_tenants (tenant_id);
CREATE INDEX IF NOT EXISTS idx_invoices_contract_status ON invoices (contract_id, status);
CREATE INDEX IF NOT EXISTS idx_invoices_due_date ON invoices (due_date);
CREATE INDEX IF NOT EXISTS idx_payments_invoice ON payments (invoice_id);
CREATE INDEX IF NOT EXISTS idx_meter_readings_meter_date ON meter_readings (meter_id, reading_date);
CREATE INDEX IF NOT EXISTS idx_audit_logs_entity ON audit_logs (entity_type, entity_id);
CREATE INDEX IF NOT EXISTS idx_maintenance_room_status ON maintenance_requests (room_id, status);

-- ========== REFRESH TOKEN ==========
CREATE TABLE IF NOT EXISTS refresh_tokens (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT         NOT NULL REFERENCES users (id),
    token_hash      VARCHAR(64)    NOT NULL UNIQUE,
    expires_at      TIMESTAMPTZ    NOT NULL,
    revoked         BOOLEAN        NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMPTZ    NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_refresh_tokens_user ON refresh_tokens (user_id);
