-- ============================================================
-- Analytics Service (claimsurex_analytics)
-- Table: claims_reports
-- Note: Column is "averagetat" (snake_case from camelCase averageTAT).
-- ============================================================

INSERT IGNORE INTO claims_reports (report_id, scope, scope_value, total_claims, approved_claims, rejected_claims, settled_claims, total_amount_paid, averagetat, loss_ratio, denial_rate, total_fraud_flags, generated_date, status) VALUES
(1,  'PRODUCT', 'AUTO',         120, 85,  20,  75,  9500000.00,  8.5,  79.17, 16.67, 12, '2026-04-01 09:00:00', 'PUBLISHED'),
(2,  'PRODUCT', 'HEALTH',        95, 78,  10,  70,  7200000.00,  5.2,  75.79, 10.53,  4, '2026-04-01 09:10:00', 'PUBLISHED'),
(3,  'PRODUCT', 'HOME',          45, 30,   8,  25, 18000000.00, 12.0,  55.56, 17.78,  6, '2026-04-01 09:20:00', 'PUBLISHED'),
(4,  'PRODUCT', 'LIFE',          30, 22,   5,  20, 50000000.00, 15.0,  66.67, 16.67,  3, '2026-04-01 09:30:00', 'PUBLISHED'),
(5,  'PERIOD',  'Q1-2026',      290, 215, 43, 190, 84700000.00,  9.3,  65.52, 14.83, 25, '2026-04-01 10:00:00', 'PUBLISHED'),
(6,  'REGION',  'North India',  110, 80,  15,  72, 32000000.00, 10.1,  65.45, 13.64,  9, '2026-04-01 10:30:00', 'GENERATED'),
(7,  'REGION',  'South India',   85, 62,  12,  55, 28000000.00,  7.8,  64.71, 14.12,  7, '2026-04-01 10:45:00', 'PUBLISHED'),
(8,  'REGION',  'West India',    75, 55,   8,  48, 21000000.00,  8.2,  64.00, 10.67,  5, '2026-04-01 11:00:00', 'PUBLISHED'),
(9,  'PERIOD',  'Q4-2025',      265, 198, 35, 175, 72500000.00,  8.9,  66.42, 13.21, 18, '2026-01-05 10:00:00', 'ARCHIVED'),
(10, 'PERIOD',  'Q3-2025',      240, 178, 30, 160, 65000000.00,  9.1,  66.67, 12.50, 15, '2025-10-05 10:00:00', 'ARCHIVED');

INSERT IGNORE INTO analytics_events (event_id, claim_id, event_type, amount, event_date, status, created_at) VALUES
(1, 1,  'CLAIM_FILED',     0.00,        '2026-03-10', 'FILED',        '2026-03-10 10:30:00'),
(2, 1,  'ASSESSMENT_DONE', 85000.00,    '2026-03-15', 'COMPLETED',    '2026-03-15 14:00:00'),
(3, 1,  'CLAIM_APPROVED',  80000.00,    '2026-03-22', 'APPROVED',     '2026-03-22 09:30:00'),
(4, 1,  'PAYMENT_DONE',    80000.00,    '2026-03-27', 'COMPLETED',    '2026-03-27 14:30:00'),
(5, 3,  'CLAIM_FILED',     0.00,        '2026-04-01', 'FILED',        '2026-04-01 09:00:00'),
(6, 3,  'CLAIM_APPROVED',  120000.00,   '2026-04-08', 'APPROVED',     '2026-04-08 11:00:00'),
(7, 6,  'CLAIM_FILED',     0.00,        '2026-03-30', 'FILED',        '2026-03-30 16:30:00'),
(8, 6,  'FRAUD_FLAGGED',   5000000.00,  '2026-04-04', 'CRITICAL',     '2026-04-04 11:00:00'),
(9, 5,  'CLAIM_SETTLED',   280000.00,   '2026-01-25', 'SETTLED',      '2026-01-25 16:00:00'),
(10, 8, 'CLAIM_APPROVED',  375000.00,   '2026-03-28', 'APPROVED',     '2026-03-28 13:00:00');
