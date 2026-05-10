-- ============================================================
-- Claim Adjudication Service (claim_adjudication_db)
-- Table: adjudication
--
-- approver_id: 2 (manager) for high-value, 4 (adjuster) for routine.
-- Decision values: Approve, Reject, Partial (note mixed-case enum).
-- ============================================================

INSERT IGNORE INTO adjudication (adjudication_id, claim_id, decision_type, decision_date, approver_id, reason) VALUES
(1,  1,  'Approve', '2026-03-22', 4, 'Claim verified. Damage confirmed by assessor. Approved for full payout.'),
(2,  2,  'Partial', '2026-04-02', 2, 'Partial approval. Pre-existing wall damage deducted from settlement.'),
(3,  3,  'Approve', '2026-04-08', 4, 'Hospital records verified. Full hospitalization cost approved.'),
(4,  4,  'Reject',  '2026-03-10', 2, 'Insufficient evidence. Police FIR does not match claim timeline.'),
(5,  5,  'Approve', '2026-01-20', 4, 'Flood damage confirmed by municipal records. Settlement completed.'),
(6,  8,  'Approve', '2026-03-28', 4, 'Cardiac ICU bills verified. Full claim amount approved.'),
(7,  10, 'Approve', '2026-03-05', 4, 'Pothole damage confirmed. Municipal records and workshop quote verified.'),
(8,  11, 'Approve', '2026-02-10', 4, 'Surgery and physio bills verified. Approved for full amount.'),
(9,  12, 'Partial', '2026-03-20', 2, 'Garage structural damage approved. Vehicle claim pending additional docs.'),
(10, 13, 'Approve', '2026-03-18', 2, 'Oncology treatment plan approved. Chemotherapy cost covered.'),
(11, 16, 'Approve', '2026-02-08', 4, 'Roof damage and interior restoration approved. Full claim paid.'),
(12, 17, 'Approve', '2026-04-05', 4, 'Truck at fault confirmed. Rear damage repair approved.'),
(13, 18, 'Approve', '2026-02-25', 4, 'Maternity bills within policy limit. Approved.'),
(14, 7,  'Partial', '2026-04-18', 2, 'Burglary confirmed. High-value items without proof of ownership rejected.'),
(15, 24, 'Approve', '2026-01-25', 4, 'Typhoid hospitalization approved. Bills within coverage limit.');
