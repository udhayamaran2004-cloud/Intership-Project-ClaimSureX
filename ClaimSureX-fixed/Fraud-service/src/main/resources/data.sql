-- ============================================================
-- Fraud Service (claimsurex_fraud_db)
-- Tables: fraud_checks, compliance_records
-- ============================================================

INSERT IGNORE INTO fraud_checks (fraud_id, claim_id, rule_triggered, severity, flagged_date, status) VALUES
(1,  4,  'Multiple claims in short period from same policy',          'HIGH',     '2026-02-20', 'OPEN'),
(2,  1,  'Claim filed immediately after policy inception',            'LOW',      '2026-03-11', 'RESOLVED'),
(3,  6,  'High-value life claim — accidental death',                  'MEDIUM',   '2026-03-29', 'OPEN'),
(4,  2,  'Fire claim — suspicious timing post policy renewal',        'MEDIUM',   '2026-03-21', 'UNDER_REVIEW'),
(5,  7,  'Burglary claim — no CCTV evidence available',               'HIGH',     '2026-04-06', 'OPEN'),
(6,  9,  'Auto claim — claimant history of multiple accidents',       'HIGH',     '2026-04-11', 'UNDER_REVIEW'),
(7,  14, 'Accidental death — policy taken less than 6 months ago',    'CRITICAL', '2026-04-04', 'ESCALATED'),
(8,  15, 'Vehicle theft — high-risk area, no witnesses',              'MEDIUM',   '2026-04-09', 'OPEN'),
(9,  12, 'Fire damage coincides with renovation claims nearby',       'MEDIUM',   '2026-03-02', 'RESOLVED'),
(10, 19, 'Industrial accident — employer disputed liability',         'MEDIUM',   '2026-03-21', 'UNDER_REVIEW'),
(11, 10, 'Pothole claim — same customer claimed twice this year',     'LOW',      '2026-02-24', 'RESOLVED'),
(12, 22, 'Animal collision — no wildlife officer report filed',       'LOW',      '2026-04-13', 'OPEN'),
(13, 23, 'Stroke claim — pre-existing condition suspected',           'MEDIUM',   '2026-04-19', 'UNDER_REVIEW'),
(14, 25, 'Catalytic converter theft — serial claimant flag',          'HIGH',     '2026-02-06', 'OPEN'),
(15, 21, 'Fire claim — second fire claim in 18 months',               'CRITICAL', '2026-03-31', 'ESCALATED');

INSERT IGNORE INTO compliance_records (compliance_id, claim_id, check_type, result, checked_date, notes) VALUES
(1,  1,  'KYC',        'PASS', '2026-03-13', 'Customer identity verified via Aadhaar and PAN card.'),
(2,  1,  'REGULATORY', 'PASS', '2026-03-13', 'All IRDAI compliance requirements met for auto claims.'),
(3,  4,  'AML',        'FAIL', '2026-02-19', 'Transaction pattern flagged. Escalated to compliance team.'),
(4,  3,  'KYC',        'PASS', '2026-04-03', 'KYC documents verified. No discrepancies found.'),
(5,  6,  'KYC',        'PASS', '2026-03-31', 'Beneficiary identity documents verified successfully.'),
(6,  6,  'REGULATORY', 'PASS', '2026-03-31', 'Life claim regulatory requirements met. Death certificate verified.'),
(7,  2,  'KYC',        'PASS', '2026-03-21', 'Property owner identity confirmed via documents.'),
(8,  7,  'KYC',        'PASS', '2026-04-06', 'Homeowner identity verified via utility bills and Aadhaar.'),
(9,  7,  'AML',        'PASS', '2026-04-06', 'No suspicious financial activity. Normal transaction history.'),
(10, 8,  'KYC',        'PASS', '2026-03-17', 'ICU patient identity confirmed. Hospital records matched.'),
(11, 9,  'REGULATORY', 'PASS', '2026-04-11', 'Auto claim regulatory checklist completed.'),
(12, 13, 'KYC',        'PASS', '2026-03-07', 'Patient identity and policy documents verified.'),
(13, 13, 'REGULATORY', 'PASS', '2026-03-07', 'Critical illness claim meets all regulatory conditions.'),
(14, 14, 'KYC',        'FAIL', '2026-04-04', 'Beneficiary address mismatch. Additional documents requested.'),
(15, 19, 'AML',        'PASS', '2026-03-21', 'No AML flags. Industrial accident claim is legitimate.'),
(16, 5,  'KYC',        'PASS', '2026-01-08', 'Flood claim — property ownership confirmed.'),
(17, 5,  'REGULATORY', 'PASS', '2026-01-08', 'All flood claim regulations satisfied.'),
(18, 16, 'KYC',        'PASS', '2026-01-27', 'Homeowner verified. Roof damage claim documents in order.'),
(19, 18, 'KYC',        'PASS', '2026-02-12', 'Maternity claimant identity verified. Hospital confirmed admission.'),
(20, 15, 'AML',        'FAIL', '2026-04-09', 'Third vehicle theft claim in 3 years. Pattern flagged for review.');
