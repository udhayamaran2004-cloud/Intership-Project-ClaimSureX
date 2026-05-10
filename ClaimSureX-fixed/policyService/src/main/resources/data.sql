-- ============================================================
-- Policy Service — policies + coverages (ApplicationDB)
-- INSERT IGNORE avoids duplicates on restart.
--
-- Customer ID convention (matches gateway_users):
--   6  - customer (test customer)
--   7  - sarah_c
--   8  - rahul_p
--   9  - priya_m
--   10 - james_w
-- ============================================================

INSERT IGNORE INTO policies (policy_id, policy_number, customer_id, product_type, effective_date, expiry_date, status) VALUES
(1,  'POL-AUTO-001',   6,  'AUTO',   '2026-01-01', '2027-12-31', 'ACTIVE'),
(2,  'POL-HOME-001',   6,  'HOME',   '2025-08-01', '2027-07-31', 'ACTIVE'),
(3,  'POL-HEALTH-001', 6,  'HEALTH', '2026-02-01', '2027-01-31', 'ACTIVE'),
(4,  'POL-LIFE-001',   7,  'LIFE',   '2024-01-01', '2034-12-31', 'ACTIVE'),
(5,  'POL-AUTO-002',   7,  'AUTO',   '2025-06-01', '2027-05-31', 'ACTIVE'),
(6,  'POL-HOME-002',   7,  'HOME',   '2025-04-01', '2027-03-31', 'ACTIVE'),
(7,  'POL-HEALTH-002', 8,  'HEALTH', '2025-02-01', '2027-01-31', 'ACTIVE'),
(8,  'POL-AUTO-003',   8,  'AUTO',   '2025-07-01', '2027-06-30', 'ACTIVE'),
(9,  'POL-LIFE-002',   8,  'LIFE',   '2024-06-01', '2034-05-31', 'ACTIVE'),
(10, 'POL-AUTO-004',   9,  'AUTO',   '2024-08-01', '2026-07-31', 'ACTIVE'),
(11, 'POL-HEALTH-003', 9,  'HEALTH', '2025-01-15', '2027-01-14', 'ACTIVE'),
(12, 'POL-HOME-003',   9,  'HOME',   '2025-05-01', '2027-04-30', 'ACTIVE'),
(13, 'POL-AUTO-005',   10, 'AUTO',   '2022-01-01', '2023-12-31', 'EXPIRED'),
(14, 'POL-HEALTH-004', 10, 'HEALTH', '2025-09-01', '2027-08-31', 'ACTIVE'),
(15, 'POL-LIFE-003',   10, 'LIFE',   '2023-03-01', '2033-02-28', 'ACTIVE'),
(16, 'POL-AUTO-006',   10, 'AUTO',   '2025-10-01', '2027-09-30', 'ACTIVE'),
(17, 'POL-HOME-004',   6,  'HOME',   '2024-11-01', '2026-10-31', 'INACTIVE'),
(18, 'POL-AUTO-007',   7,  'AUTO',   '2025-12-01', '2027-11-30', 'ACTIVE'),
(19, 'POL-HEALTH-005', 8,  'HEALTH', '2024-04-01', '2026-03-31', 'ACTIVE'),
(20, 'POL-LIFE-004',   9,  'LIFE',   '2024-09-01', '2034-08-31', 'ACTIVE');

INSERT IGNORE INTO coverages (coverage_id, policy_id, coverage_type, limit_amount, deductible, exclusions_json) VALUES
(1,  1,  'Comprehensive',          500000.00,  10000.00, '{"exclusions":["Wear and Tear","Mechanical Breakdown"]}'),
(2,  1,  'Third Party Liability',  300000.00,   5000.00, '{"exclusions":["Intentional Damage"]}'),
(3,  2,  'Fire and Flood',        2000000.00,  25000.00, '{"exclusions":["Earthquake","Landslide"]}'),
(4,  2,  'Burglary',               500000.00,  10000.00, '{"exclusions":["Unoccupied > 30 days"]}'),
(5,  3,  'Hospitalization',       1000000.00,   2000.00, '{"exclusions":["Cosmetic Surgery","Pre-existing"]}'),
(6,  3,  'Critical Illness',       500000.00,      0.00, '{"exclusions":["Self-inflicted"]}'),
(7,  4,  'Term Life',             5000000.00,      0.00, '{"exclusions":["Suicide within 2 years"]}'),
(8,  5,  'Third Party Only',       100000.00,   3000.00, '{"exclusions":[]}'),
(9,  6,  'Fire and Flood',        1500000.00,  20000.00, '{"exclusions":["Earthquake"]}'),
(10, 6,  'Home Contents',          300000.00,   5000.00, '{"exclusions":["Jewellery > 50000"]}'),
(11, 7,  'Hospitalization',        800000.00,   1500.00, '{"exclusions":["Dental","Optical"]}'),
(12, 8,  'Comprehensive',          450000.00,   8000.00, '{"exclusions":["Racing","Commercial Use"]}'),
(13, 8,  'Personal Accident',      200000.00,      0.00, '{"exclusions":[]}'),
(14, 9,  'Whole Life',            3000000.00,      0.00, '{"exclusions":["War","Terrorism"]}'),
(15, 10, 'Comprehensive',          600000.00,  12000.00, '{"exclusions":["Wear and Tear"]}'),
(16, 11, 'Outpatient Care',        200000.00,   1000.00, '{"exclusions":["Pre-existing conditions"]}'),
(17, 12, 'Fire',                  1000000.00,  15000.00, '{"exclusions":["Wilful Neglect"]}'),
(18, 14, 'Maternity Cover',        150000.00,      0.00, '{"exclusions":["IVF"]}'),
(19, 15, 'Term Life',             2500000.00,      0.00, '{"exclusions":["Suicide within 1 year"]}'),
(20, 16, 'Zero Depreciation',      700000.00,   5000.00, '{"exclusions":["Tyre Damage"]}'),
(21, 17, 'Landlord Protection',    800000.00,  10000.00, '{"exclusions":["Tenant Damage"]}'),
(22, 18, 'Comprehensive',          550000.00,   9000.00, '{"exclusions":["Drink Driving"]}'),
(23, 19, 'Day Care Procedures',    100000.00,    500.00, '{"exclusions":[]}'),
(24, 20, 'Endowment Plan',        4000000.00,      0.00, '{"exclusions":["War"]}');
