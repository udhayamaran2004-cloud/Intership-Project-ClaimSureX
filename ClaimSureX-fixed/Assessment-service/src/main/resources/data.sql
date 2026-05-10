-- ============================================================
-- Assessment Service (claimsurex_assessment_db)
-- Tables: assessments, investigations, adjuster_tasks
--
-- User ID convention:
--   2 - manager (approver/oversight)
--   4 - adjuster (assessor_id, adjuster_id)
--   5 - investigator (investigator_id)
-- ============================================================

INSERT IGNORE INTO assessments (assessment_id, claim_id, assessor_id, assessment_date, estimated_loss, notes, status) VALUES
(1,  1,  4, '2026-03-15', 85000.00,   'Rear bumper and tail lights damaged. Authorized workshop quote obtained.',         'COMPLETED'),
(2,  2,  4, '2026-03-25', 450000.00,  'Ground floor heavily damaged. Structural engineer report obtained.',               'IN_PROGRESS'),
(3,  3,  4, '2026-04-05', 120000.00,  'Hospital bills and surgery records verified. All within coverage.',                'COMPLETED'),
(4,  5,  4, '2026-01-10', 280000.00,  'Basement and furniture damage assessed. Flood level recorded.',                   'COMPLETED'),
(5,  6,  4, '2026-04-02', 5000000.00, 'Death certificate and accident report reviewed. Beneficiary verified.',           'PENDING'),
(6,  8,  4, '2026-03-20', 380000.00,  'ICU bills reviewed. Cardiac stent procedure costs verified.',                    'COMPLETED'),
(7,  10, 4, '2026-02-25', 95000.00,   'Front axle and tyre replacement quoted by authorized dealer.',                   'COMPLETED'),
(8,  11, 4, '2026-01-25', 145000.00,  'Orthopaedic surgery and physiotherapy bills verified.',                          'COMPLETED'),
(9,  12, 4, '2026-03-05', 620000.00,  'Garage structure and vehicle damage jointly assessed.',                          'IN_PROGRESS'),
(10, 13, 4, '2026-03-10', 250000.00,  'Oncology treatment plan reviewed. First cycle costs estimated.',                 'COMPLETED'),
(11, 16, 4, '2026-02-01', 890000.00,  'Roof and interior damage assessed by structural engineer.',                      'COMPLETED'),
(12, 17, 4, '2026-03-28', 110000.00,  'Rear damage assessed. Repair estimate from dealer obtained.',                   'IN_PROGRESS'),
(13, 18, 4, '2026-02-15', 85000.00,   'Maternity bills including delivery and post-natal care verified.',               'COMPLETED'),
(14, 19, 4, '2026-03-22', 4500000.00, 'Industrial accident report reviewed. Employer liability noted.',                 'PENDING'),
(15, 9,  4, '2026-04-15', 210000.00,  'Side panel and airbag replacement costs estimated.',                            'OPEN');

INSERT IGNORE INTO investigations (investigation_id, claim_id, investigator_id, investigation_date, findings, risk_score, status) VALUES
(1,  1,  5, '2026-03-12', 'CCTV footage reviewed. Accident confirmed. Other driver at fault per traffic camera.',  3, 'COMPLETED'),
(2,  2,  5, '2026-03-22', 'Fire brigade report obtained. Cause: electrical short circuit. No foul play suspected.',2, 'COMPLETED'),
(3,  4,  5, '2026-02-18', 'Police FIR verified. No vehicle recovery so far. Surveillance cameras checked nearby.', 5, 'IN_PROGRESS'),
(4,  6,  5, '2026-03-30', 'Accident site inspected. Traffic police report matches claim. Witnesses confirmed.',    2, 'COMPLETED'),
(5,  7,  5, '2026-04-08', 'Break-in confirmed. Lock tampered. Neighbour witness statement recorded.',              4, 'IN_PROGRESS'),
(6,  9,  5, '2026-04-12', 'Intersection CCTV reviewed. Fault appears shared. Risk moderate.',                     4, 'OPEN'),
(7,  12, 5, '2026-03-03', 'Electrician report confirms short circuit. Insurance assessor agreed.',                 2, 'COMPLETED'),
(8,  14, 5, '2026-04-05', 'Drowning incident confirmed by post-mortem report. No suspicious circumstances.',      1, 'COMPLETED'),
(9,  15, 5, '2026-04-10', 'No CCTV. Police FIR filed. Risk score elevated due to high claim amount.',            6, 'IN_PROGRESS'),
(10, 19, 5, '2026-03-20', 'Industrial accident confirmed. Multiple witnesses. Employer issued notice.',           2, 'COMPLETED'),
(11, 10, 5, '2026-02-23', 'Pothole damage verified by municipal records. No fraud indicators.',                   2, 'COMPLETED'),
(12, 17, 5, '2026-03-24', 'Loading dock CCTV confirms truck at fault. Driver statement collected.',               1, 'COMPLETED');

INSERT IGNORE INTO adjuster_tasks (task_id, claim_id, adjuster_id, task_description, due_date, status) VALUES
(1,  1,  4, 'Collect repair estimates from three authorized workshops.',              '2026-03-20', 'COMPLETED'),
(2,  2,  4, 'Obtain structural engineer and fire brigade report for property.',       '2026-04-01', 'IN_PROGRESS'),
(3,  3,  4, 'Verify hospital bills and discharge summary from Apollo Hospital.',      '2026-04-10', 'COMPLETED'),
(4,  4,  4, 'Follow up on police FIR status and vehicle tracker report.',            '2026-03-05', 'IN_PROGRESS'),
(5,  5,  4, 'Document flood damage photographs and municipal flood level report.',   '2026-01-15', 'COMPLETED'),
(6,  6,  4, 'Collect death certificate, FIR, PM report, and beneficiary documents.', '2026-04-10', 'PENDING'),
(7,  7,  4, 'Obtain police FIR and itemised list of stolen goods.',                  '2026-04-12', 'IN_PROGRESS'),
(8,  8,  4, 'Verify ICU admission records and cardiology bills from hospital.',      '2026-03-25', 'COMPLETED'),
(9,  9,  4, 'Get vehicle inspection report from authorized dealer.',                 '2026-04-18', 'PENDING'),
(10, 10, 4, 'Obtain roadside assistance report and repair estimate for axle.',       '2026-02-28', 'COMPLETED'),
(11, 11, 4, 'Collect orthopaedic surgeon bills and physiotherapy records.',         '2026-01-30', 'COMPLETED'),
(12, 12, 4, 'Get electrical fault report and garage structural assessment.',         '2026-03-10', 'IN_PROGRESS'),
(13, 13, 4, 'Collect oncology treatment plan and initial bills from hospital.',      '2026-03-15', 'COMPLETED'),
(14, 14, 4, 'Verify post-mortem report and swimming pool management statement.',     '2026-04-10', 'PENDING'),
(15, 15, 4, 'Follow up with police for FIR and check dealer CCTV footage.',         '2026-04-15', 'IN_PROGRESS'),
(16, 16, 4, 'Obtain roof damage assessment and contractor repair estimate.',         '2026-02-05', 'COMPLETED'),
(17, 17, 4, 'Get CCTV footage from loading dock and truck company report.',         '2026-03-30', 'IN_PROGRESS'),
(18, 18, 4, 'Verify maternity hospital bills and delivery certificate.',            '2026-02-20', 'COMPLETED'),
(19, 19, 4, 'Collect industrial accident FIR and employer liability insurance.',    '2026-03-28', 'PENDING'),
(20, 6,  4, 'Verify beneficiary bank details and KYC documents.',                   '2026-04-15', 'PENDING');
