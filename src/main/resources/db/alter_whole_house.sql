-- Nâng cấp cho thuê nguyên căn (chạy trên DB motel đã có dữ liệu)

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

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint WHERE conname = 'contracts_property_id_fkey'
    ) THEN
        ALTER TABLE contracts
            ADD CONSTRAINT contracts_property_id_fkey
            FOREIGN KEY (property_id) REFERENCES properties (id);
    END IF;
END $$;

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
