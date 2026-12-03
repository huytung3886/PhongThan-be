-- Dữ liệu mẫu theo mục 28 tài liệu nghiệp vụ
-- Đăng nhập mẫu (mật khẩu đã hash BCrypt trong DB):
--   owner   / 123456  (OWNER)
--   manager / 123456  (MANAGER)
--   staff   / 123456  (STAFF)

CREATE EXTENSION IF NOT EXISTS pgcrypto;

INSERT INTO users (username, password_hash, full_name, email, phone, role)
VALUES
    ('owner',   crypt('123456', gen_salt('bf', 10)), 'Chủ nhà trọ',     'owner@motel.local',   '0900000001', 'OWNER'),
    ('manager', crypt('123456', gen_salt('bf', 10)), 'Quản lý nhà trọ', 'manager@motel.local', '0900000002', 'MANAGER'),
    ('staff',   crypt('123456', gen_salt('bf', 10)), 'Nhân viên',       'staff@motel.local',   '0900000003', 'STAFF')
ON CONFLICT (username) DO UPDATE
SET password_hash = EXCLUDED.password_hash,
    full_name     = EXCLUDED.full_name,
    email         = EXCLUDED.email,
    phone         = EXCLUDED.phone,
    role          = EXCLUDED.role,
    is_active     = TRUE,
    updated_at    = NOW();

INSERT INTO properties (owner_id, name, address, floor_count, status, description)
SELECT id, 'Nhà A', '123 Nguyễn Trãi, Hà Nội', 3, 'ACTIVE', 'Nhà trọ mẫu A'
FROM users WHERE username = 'owner'
AND NOT EXISTS (SELECT 1 FROM properties WHERE name = 'Nhà A');

INSERT INTO properties (owner_id, name, address, floor_count, status, description)
SELECT id, 'Nhà B', '456 Lê Lợi, Hà Nội', 4, 'ACTIVE', 'Nhà trọ mẫu B'
FROM users WHERE username = 'owner'
AND NOT EXISTS (SELECT 1 FROM properties WHERE name = 'Nhà B');

INSERT INTO property_staff (property_id, user_id)
SELECT p.id, u.id
FROM properties p
CROSS JOIN users u
WHERE u.username IN ('manager', 'staff')
  AND NOT EXISTS (
      SELECT 1 FROM property_staff ps
      WHERE ps.property_id = p.id AND ps.user_id = u.id
  );

INSERT INTO rooms (property_id, room_number, floor, capacity, base_price, deposit_amount, status)
SELECT p.id, v.room_number, v.floor, v.capacity, v.base_price, v.deposit_amount, v.status
FROM properties p
JOIN (VALUES
    ('Nhà A', '101', 1, 2, 3500000, 7000000, 'OCCUPIED'),
    ('Nhà A', '102', 1, 3, 4200000, 8000000, 'AVAILABLE'),
    ('Nhà A', '103', 1, 3, 4500000, 9000000, 'MAINTENANCE'),
    ('Nhà B', '201', 2, 4, 5000000, 10000000, 'OCCUPIED')
) AS v(property_name, room_number, floor, capacity, base_price, deposit_amount, status)
  ON p.name = v.property_name
WHERE NOT EXISTS (
    SELECT 1 FROM rooms r WHERE r.property_id = p.id AND r.room_number = v.room_number
);

INSERT INTO room_price_histories (room_id, price, effective_from, effective_to, note)
SELECT r.id, 3000000, DATE '2026-01-01', DATE '2026-06-30', 'Giá cũ'
FROM rooms r
JOIN properties p ON p.id = r.property_id
WHERE p.name = 'Nhà A' AND r.room_number = '101'
AND NOT EXISTS (SELECT 1 FROM room_price_histories WHERE room_id = r.id);

INSERT INTO room_price_histories (room_id, price, effective_from, note)
SELECT r.id, 3500000, DATE '2026-07-01', 'Giá hiện tại'
FROM rooms r
JOIN properties p ON p.id = r.property_id
WHERE p.name = 'Nhà A' AND r.room_number = '101'
AND NOT EXISTS (
    SELECT 1 FROM room_price_histories WHERE room_id = r.id AND effective_from = DATE '2026-07-01'
);

INSERT INTO tenants (full_name, phone, email, gender, identity_number)
SELECT * FROM (VALUES
    ('Nguyễn Văn A', '0911111111', 'a@example.com', 'MALE', '001234567890'),
    ('Trần Thị B', '0922222222', 'b@example.com', 'FEMALE', '001234567891'),
    ('Lê Văn C', '0933333333', 'c@example.com', 'MALE', '001234567892')
) AS v(full_name, phone, email, gender, identity_number)
WHERE NOT EXISTS (SELECT 1 FROM tenants t WHERE t.identity_number = v.identity_number);

INSERT INTO contracts (contract_code, contract_type, property_id, room_id, start_date, end_date, rent_amount, deposit_amount, payment_cycle, due_day, status)
SELECT v.code, 'ROOM', p.id, r.id, v.start_date, v.end_date, v.rent, v.deposit, 'MONTHLY', 5, v.status
FROM rooms r
JOIN properties p ON p.id = r.property_id
JOIN (VALUES
    ('CT-101', 'Nhà A', '101', DATE '2026-07-01', DATE '2027-06-30', 3500000::numeric, 7000000::numeric, 'ACTIVE'),
    ('CT-102', 'Nhà A', '102', DATE '2026-01-01', DATE '2026-08-31', 4200000::numeric, 8000000::numeric, 'TERMINATED'),
    ('CT-201', 'Nhà B', '201', DATE '2026-03-01', DATE '2027-02-28', 5000000::numeric, 10000000::numeric, 'ACTIVE')
) AS v(code, property_name, room_number, start_date, end_date, rent, deposit, status)
  ON p.name = v.property_name AND r.room_number = v.room_number
WHERE NOT EXISTS (SELECT 1 FROM contracts c WHERE c.contract_code = v.code);

INSERT INTO contract_tenants (contract_id, tenant_id, is_primary, move_in_date)
SELECT c.id, t.id, TRUE, c.start_date
FROM contracts c
JOIN tenants t ON (
    (c.contract_code = 'CT-101' AND t.identity_number = '001234567890')
    OR (c.contract_code = 'CT-102' AND t.identity_number = '001234567891')
    OR (c.contract_code = 'CT-201' AND t.identity_number = '001234567892')
)
WHERE NOT EXISTS (
    SELECT 1 FROM contract_tenants ct WHERE ct.contract_id = c.id AND ct.tenant_id = t.id
);

INSERT INTO deposit_transactions (contract_id, type, amount, reason)
SELECT c.id, 'COLLECT', c.deposit_amount, 'Thu cọc khi ký hợp đồng'
FROM contracts c
WHERE NOT EXISTS (SELECT 1 FROM deposit_transactions d WHERE d.contract_id = c.id);

INSERT INTO services (property_id, code, name, billing_type, unit_price)
SELECT p.id, v.code, v.name, v.billing_type, v.unit_price
FROM properties p
CROSS JOIN (VALUES
    ('INTERNET', 'Internet', 'FIXED', 100000::numeric),
    ('CLEANING', 'Vệ sinh', 'FIXED', 100000::numeric),
    ('PARKING', 'Gửi xe', 'PER_UNIT', 150000::numeric)
) AS v(code, name, billing_type, unit_price)
WHERE NOT EXISTS (
    SELECT 1 FROM services s WHERE s.property_id = p.id AND s.code = v.code
);

INSERT INTO meters (room_id, meter_type, meter_code, unit, unit_price)
SELECT r.id, v.meter_type, v.meter_code, v.unit, v.unit_price
FROM rooms r
JOIN properties p ON p.id = r.property_id
JOIN (VALUES
    ('Nhà A', '101', 'ELECTRICITY', 'E-101', 'kWh', 4000::numeric),
    ('Nhà A', '101', 'WATER', 'W-101', 'm3', 30000::numeric),
    ('Nhà B', '201', 'ELECTRICITY', 'E-201', 'kWh', 4000::numeric),
    ('Nhà B', '201', 'WATER', 'W-201', 'm3', 30000::numeric)
) AS v(property_name, room_number, meter_type, meter_code, unit, unit_price)
  ON p.name = v.property_name AND r.room_number = v.room_number
WHERE NOT EXISTS (
    SELECT 1 FROM meters m WHERE m.room_id = r.id AND m.meter_type = v.meter_type
);

INSERT INTO invoices (invoice_code, contract_id, room_id, period_start, period_end, issue_date, due_date, total_amount, paid_amount, status)
SELECT v.code, c.id, c.room_id, v.period_start, v.period_end, v.issue_date, v.due_date, v.total, v.paid, v.status
FROM contracts c
JOIN (VALUES
    ('INV-001', 'CT-101', DATE '2026-08-01', DATE '2026-08-31', DATE '2026-09-01', DATE '2026-09-05', 4250000::numeric, 4250000::numeric, 'PAID'),
    ('INV-002', 'CT-102', DATE '2026-08-01', DATE '2026-08-31', DATE '2026-09-01', DATE '2026-09-05', 4500000::numeric, 0::numeric, 'OVERDUE'),
    ('INV-003', 'CT-201', DATE '2026-08-01', DATE '2026-08-31', DATE '2026-09-01', DATE '2026-09-05', 5600000::numeric, 2000000::numeric, 'PARTIALLY_PAID')
) AS v(code, contract_code, period_start, period_end, issue_date, due_date, total, paid, status)
  ON c.contract_code = v.contract_code
WHERE NOT EXISTS (SELECT 1 FROM invoices i WHERE i.invoice_code = v.code);

INSERT INTO invoice_items (invoice_id, item_type, description, quantity, unit_price, amount)
SELECT i.id, v.item_type, v.description, v.quantity, v.unit_price, v.amount
FROM invoices i
JOIN (VALUES
    ('INV-001', 'ROOM_RENT', 'Tiền phòng', 1, 3500000::numeric, 3500000::numeric),
    ('INV-001', 'ELECTRICITY', 'Điện', 100, 4000::numeric, 400000::numeric),
    ('INV-001', 'WATER', 'Nước', 5, 30000::numeric, 150000::numeric),
    ('INV-001', 'INTERNET', 'Internet', 1, 100000::numeric, 100000::numeric),
    ('INV-001', 'CLEANING', 'Vệ sinh', 1, 100000::numeric, 100000::numeric),
    ('INV-002', 'ROOM_RENT', 'Tiền phòng', 1, 4200000::numeric, 4200000::numeric),
    ('INV-002', 'INTERNET', 'Internet', 1, 100000::numeric, 100000::numeric),
    ('INV-002', 'CLEANING', 'Vệ sinh', 1, 200000::numeric, 200000::numeric),
    ('INV-003', 'ROOM_RENT', 'Tiền phòng', 1, 5000000::numeric, 5000000::numeric),
    ('INV-003', 'ELECTRICITY', 'Điện', 100, 4000::numeric, 400000::numeric),
    ('INV-003', 'WATER', 'Nước', 4, 30000::numeric, 120000::numeric),
    ('INV-003', 'INTERNET', 'Internet', 1, 80000::numeric, 80000::numeric)
) AS v(invoice_code, item_type, description, quantity, unit_price, amount)
  ON i.invoice_code = v.invoice_code
WHERE NOT EXISTS (SELECT 1 FROM invoice_items ii WHERE ii.invoice_id = i.id);

INSERT INTO payments (invoice_id, amount, method, paid_at)
SELECT i.id, 4250000, 'BANK_TRANSFER', TIMESTAMPTZ '2026-09-03 10:00:00+07'
FROM invoices i WHERE i.invoice_code = 'INV-001'
AND NOT EXISTS (SELECT 1 FROM payments p WHERE p.invoice_id = i.id);

INSERT INTO payments (invoice_id, amount, method, paid_at)
SELECT i.id, 2000000, 'CASH', TIMESTAMPTZ '2026-09-04 14:00:00+07'
FROM invoices i WHERE i.invoice_code = 'INV-003'
AND NOT EXISTS (SELECT 1 FROM payments p WHERE p.invoice_id = i.id);

INSERT INTO room_assets (room_id, name, quantity, condition)
SELECT r.id, v.name, v.quantity, v.condition
FROM rooms r
JOIN properties p ON p.id = r.property_id
JOIN (VALUES
    ('Nhà A', '101', 'Giường', 1, 'GOOD'),
    ('Nhà A', '101', 'Điều hòa', 1, 'GOOD'),
    ('Nhà A', '101', 'Tủ lạnh', 1, 'NEW'),
    ('Nhà A', '103', 'Điều hòa', 1, 'BROKEN')
) AS v(property_name, room_number, name, quantity, condition)
  ON p.name = v.property_name AND r.room_number = v.room_number
WHERE NOT EXISTS (
    SELECT 1 FROM room_assets a WHERE a.room_id = r.id AND a.name = v.name
);

INSERT INTO maintenance_requests (room_id, title, description, priority, status, cost)
SELECT r.id, 'Sửa điều hòa phòng 103', 'Điều hòa không chạy', 'HIGH', 'IN_PROGRESS', 500000
FROM rooms r
JOIN properties p ON p.id = r.property_id
WHERE p.name = 'Nhà A' AND r.room_number = '103'
AND NOT EXISTS (SELECT 1 FROM maintenance_requests m WHERE m.room_id = r.id);

-- Cho thuê nguyên căn: Nhà B cho phép cả hai hình thức, Nhà C chỉ nguyên căn và đang trống
UPDATE properties
SET rental_type = 'BOTH',
    whole_house_price = 18000000,
    whole_house_deposit = 36000000
WHERE name = 'Nhà B';

INSERT INTO properties (owner_id, name, address, floor_count, status, description, rental_type, whole_house_price, whole_house_deposit)
SELECT id, 'Nhà C', '789 Trần Hưng Đạo, Hà Nội', 2, 'ACTIVE', 'Nhà cho thuê nguyên căn',
       'WHOLE_HOUSE', 12000000, 24000000
FROM users WHERE username = 'owner'
AND NOT EXISTS (SELECT 1 FROM properties WHERE name = 'Nhà C');

INSERT INTO rooms (property_id, room_number, floor, capacity, base_price, deposit_amount, status)
SELECT p.id, v.room_number, v.floor, v.capacity, v.base_price, v.deposit_amount, v.status
FROM properties p
JOIN (VALUES
    ('Nhà C', '301', 1, 2, 4000000, 8000000, 'AVAILABLE'),
    ('Nhà C', '302', 2, 2, 4500000, 9000000, 'AVAILABLE')
) AS v(property_name, room_number, floor, capacity, base_price, deposit_amount, status)
  ON p.name = v.property_name
WHERE NOT EXISTS (
    SELECT 1 FROM rooms r WHERE r.property_id = p.id AND r.room_number = v.room_number
);

INSERT INTO tenants (full_name, phone, email, gender, identity_number)
SELECT * FROM (VALUES
    ('Phạm Thị D', '0944444444', 'd@example.com', 'FEMALE', '001234567893')
) AS v(full_name, phone, email, gender, identity_number)
WHERE NOT EXISTS (SELECT 1 FROM tenants t WHERE t.identity_number = v.identity_number);
