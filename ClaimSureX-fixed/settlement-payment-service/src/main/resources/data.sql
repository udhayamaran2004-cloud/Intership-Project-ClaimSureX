-- ============================================================
-- Settlement Payment Service (settlement_payment_db)
-- Tables: settlement, payment, recovery
-- ============================================================

INSERT IGNORE INTO settlement (settlement_id, claim_id, approved_amount, settlement_date, status) VALUES
(1,  1,  80000.00,   '2026-03-25', 'COMPLETED'),
(2,  2,  350000.00,  '2026-04-05', 'INITIATED'),
(3,  3,  120000.00,  '2026-04-10', 'COMPLETED'),
(4,  5,  280000.00,  '2026-01-25', 'COMPLETED'),
(5,  6,  5000000.00, '2026-04-12', 'INITIATED'),
(6,  8,  375000.00,  '2026-04-01', 'COMPLETED'),
(7,  10, 92000.00,   '2026-03-08', 'COMPLETED'),
(8,  11, 142000.00,  '2026-02-15', 'COMPLETED'),
(9,  13, 248000.00,  '2026-03-22', 'COMPLETED'),
(10, 16, 875000.00,  '2026-02-12', 'COMPLETED'),
(11, 17, 108000.00,  '2026-04-08', 'INITIATED'),
(12, 18, 83000.00,   '2026-03-01', 'COMPLETED'),
(13, 24, 46000.00,   '2026-01-28', 'COMPLETED'),
(14, 7,  120000.00,  '2026-04-20', 'INITIATED'),
(15, 12, 500000.00,  '2026-03-25', 'INITIATED');

INSERT IGNORE INTO payment (payment_id, settlement_id, amount, payment_method, payment_date, status) VALUES
(1,  1,  80000.00,   'BANK_TRANSFER', '2026-03-27', 'COMPLETED'),
(2,  3,  120000.00,  'CHEQUE',        '2026-04-12', 'COMPLETED'),
(3,  4,  280000.00,  'BANK_TRANSFER', '2026-01-28', 'COMPLETED'),
(4,  6,  375000.00,  'BANK_TRANSFER', '2026-04-03', 'COMPLETED'),
(5,  7,  92000.00,   'CHEQUE',        '2026-03-10', 'COMPLETED'),
(6,  8,  142000.00,  'BANK_TRANSFER', '2026-02-18', 'COMPLETED'),
(7,  9,  248000.00,  'BANK_TRANSFER', '2026-03-24', 'COMPLETED'),
(8,  10, 875000.00,  'BANK_TRANSFER', '2026-02-15', 'COMPLETED'),
(9,  12, 83000.00,   'CHEQUE',        '2026-03-03', 'COMPLETED'),
(10, 13, 46000.00,   'BANK_TRANSFER', '2026-01-30', 'COMPLETED'),
(11, 2,  350000.00,  'BANK_TRANSFER', '2026-04-07', 'PENDING'),
(12, 5,  5000000.00, 'BANK_TRANSFER', '2026-04-15', 'PENDING'),
(13, 11, 108000.00,  'CHEQUE',        '2026-04-10', 'PENDING'),
(14, 14, 120000.00,  'BANK_TRANSFER', '2026-04-22', 'PENDING'),
(15, 15, 500000.00,  'BANK_TRANSFER', '2026-03-28', 'PENDING');

INSERT IGNORE INTO recovery (recovery_id, claim_id, recovery_type, amount_recovered, recovery_date, status) VALUES
(1,  1,  'SUBROGATION', 40000.00,  '2026-04-15', 'COMPLETED'),
(2,  5,  'SALVAGE',     15000.00,  '2026-02-10', 'COMPLETED'),
(3,  4,  'SALVAGE',     25000.00,  '2026-03-20', 'PENDING'),
(4,  10, 'SUBROGATION', 30000.00,  '2026-03-18', 'COMPLETED'),
(5,  12, 'SALVAGE',     80000.00,  '2026-03-30', 'PENDING'),
(6,  16, 'SUBROGATION', 120000.00, '2026-02-20', 'COMPLETED'),
(7,  2,  'SUBROGATION', 90000.00,  '2026-04-25', 'PENDING'),
(8,  17, 'SUBROGATION', 108000.00, '2026-04-18', 'PENDING');
