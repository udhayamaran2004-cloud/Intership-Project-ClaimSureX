-- ============================================================
-- Notification Service (claimsurex_notifications)
-- Table: notifications
-- user_id values match gateway_users IDs (1-10).
-- ============================================================

INSERT IGNORE INTO notifications (notification_id, user_id, message, category, status, created_date) VALUES
-- Customer 6 (test customer) — primary login for demos
(1,  6,  'Your claim #1 (Auto Accident) has been received and is under review.',                'CLAIM',      'READ',   '2026-03-10 11:00:00'),
(2,  6,  'Your claim #1 has been approved. Settlement of 80,000 will be processed shortly.',    'CLAIM',      'READ',   '2026-03-22 10:00:00'),
(3,  6,  'Payment of 80,000 has been transferred to your bank account for claim #1.',           'PAYMENT',    'UNREAD', '2026-03-27 14:00:00'),
(4,  6,  'Your claim #3 (Hospitalization) has been approved. Amount: 1,20,000.',                'CLAIM',      'READ',   '2026-04-08 09:00:00'),
(5,  6,  'Your claim #4 (Theft) requires FIR copy. Please upload documents.',                   'CLAIM',      'UNREAD', '2026-02-16 10:00:00'),
(6,  6,  'Your policy POL-AUTO-001 expires on 31 Dec 2027. Consider renewal.',                  'CLAIM',      'UNREAD', '2026-04-01 09:00:00'),
(7,  6,  'Claim #20 (Knee Surgery) has been filed successfully.',                               'CLAIM',      'UNREAD', '2026-04-15 08:00:00'),

-- Customer 7 (sarah_c)
(8,  7,  'Your claim #6 (Life) is under manager review. High-value claim.',                     'CLAIM',      'UNREAD', '2026-04-01 09:00:00'),
(9,  7,  'Claim #7 (Burglary) has been filed. Investigation assigned.',                         'CLAIM',      'READ',   '2026-04-05 08:00:00'),
(10, 7,  'Fraud check triggered for claim #7. Investigation ongoing.',                          'FRAUD',      'UNREAD', '2026-04-06 10:00:00'),

-- Customer 8 (rahul_p)
(11, 8,  'Claim #8 (Cardiac Arrest) approved. Settlement of 3,75,000 initiated.',               'CLAIM',      'UNREAD', '2026-03-28 12:00:00'),
(12, 8,  'Claim #9 (Auto Accident) has been filed. Adjuster assigned.',                         'CLAIM',      'UNREAD', '2026-04-10 18:00:00'),
(13, 8,  'Your claim #18 (Maternity) has been approved.',                                       'CLAIM',      'READ',   '2026-02-25 10:00:00'),
(14, 8,  'Claim #19 (Industrial Accident) is under investigation.',                             'ASSESSMENT', 'UNREAD', '2026-03-19 11:00:00'),

-- Customer 9 (priya_m)
(15, 9,  'Claim #11 (Fracture) settled. Payment of 1,42,000 transferred.',                      'PAYMENT',    'READ',   '2026-02-18 09:00:00'),
(16, 9,  'Claim #12 (Garage Fire) under assessment. Structural engineer report pending.',       'ASSESSMENT', 'UNREAD', '2026-03-01 10:00:00'),
(17, 9,  'Claim #24 (Typhoid) settled. Bills paid.',                                            'PAYMENT',    'READ',   '2026-01-30 14:00:00'),

-- Customer 10 (james_w)
(18, 10, 'Claim #13 (Critical Illness) approved. 2,48,000 settled.',                            'CLAIM',      'READ',   '2026-03-22 11:00:00'),
(19, 10, 'Claim #14 (Accidental Death) flagged for fraud review.',                              'FRAUD',      'UNREAD', '2026-04-04 12:00:00'),
(20, 10, 'Claim #15 (Car Theft) requires additional documents.',                                'CLAIM',      'UNREAD', '2026-04-09 08:00:00'),

-- Adjuster (id=4)
(21, 4,  'New adjuster task: Collect repair estimates for claim #1.',                           'ASSESSMENT', 'READ',   '2026-03-11 09:00:00'),
(22, 4,  'Task overdue: Follow up on FIR for stolen vehicle claim #4.',                         'ASSESSMENT', 'UNREAD', '2026-03-06 08:00:00'),
(23, 4,  'New task assigned: Collect death certificate for claim #6.',                          'ASSESSMENT', 'UNREAD', '2026-03-31 10:00:00'),
(24, 4,  'Claim #3 assessment completed. Ready for adjudication.',                              'ASSESSMENT', 'READ',   '2026-04-06 11:00:00'),
(25, 4,  'Claim #17 new task: Obtain CCTV footage from loading dock.',                          'ASSESSMENT', 'UNREAD', '2026-03-23 09:00:00'),

-- Manager (id=2)
(26, 2,  'Claim #4 rejected — insufficient evidence. Review if needed.',                        'CLAIM',      'READ',   '2026-03-10 15:00:00'),
(27, 2,  'Claim #6 (Life — 50L) awaiting manager review. High-value claim.',                    'CLAIM',      'UNREAD', '2026-04-01 08:00:00'),
(28, 2,  'Monthly report: 25 claims filed, 12 approved, 3 rejected in April.',                  'CLAIM',      'UNREAD', '2026-04-20 09:00:00'),
(29, 2,  'Settlement #5 (50L) initiated. Verify before disbursement.',                          'PAYMENT',    'UNREAD', '2026-04-13 10:00:00'),

-- Investigator (id=5)
(30, 5,  'Fraud check triggered for claim #4: Multiple claims in short period.',                'FRAUD',      'UNREAD', '2026-02-20 10:00:00'),
(31, 5,  'AML compliance failed for claim #4. Escalation required.',                            'FRAUD',      'READ',   '2026-02-21 09:00:00'),
(32, 5,  'New investigation assigned: Claim #9 (Auto Accident at intersection).',               'ASSESSMENT', 'UNREAD', '2026-04-12 08:00:00'),
(33, 5,  'Claim #14 investigation completed. No suspicious circumstances found.',               'ASSESSMENT', 'READ',   '2026-04-06 14:00:00'),
(34, 5,  'New investigation assigned: Claim #7 (Burglary).',                                    'ASSESSMENT', 'UNREAD', '2026-04-06 09:00:00'),
(35, 5,  'Compliance check FAIL for claim #14. Beneficiary address mismatch.',                  'FRAUD',      'UNREAD', '2026-04-04 11:00:00'),

-- Agent (id=3)
(36, 3,  'New policy POL-AUTO-001 created for customer Test Customer.',                         'CLAIM',      'READ',   '2026-01-01 09:00:00'),
(37, 3,  'Policy POL-AUTO-005 has expired. Customer notified for renewal.',                     'CLAIM',      'UNREAD', '2026-01-01 09:30:00'),

-- Admin (id=1)
(38, 1,  'System initialized. 10 users seeded, 20 policies, 25 claims loaded.',                 'CLAIM',      'READ',   '2026-04-25 08:00:00');
