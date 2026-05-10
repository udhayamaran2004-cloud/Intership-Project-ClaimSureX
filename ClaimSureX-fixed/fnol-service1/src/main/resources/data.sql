-- ============================================================
-- FNOL Service — claims + claim_documents (claimsurex_fnol)
-- reported_by_user_id matches the policy's customer_id (customers
-- file claims for their own policies). Adjusters in 1-5 also file
-- claims on a customer's behalf.
-- ============================================================

INSERT IGNORE INTO claims (claim_id, policy_id, reported_by_user_id, loss_date, loss_type, loss_description, reported_date, status) VALUES
(1,  1,  6,  '2026-03-10', 'Auto Accident',    'Rear-end collision at traffic signal. Significant bumper damage.',              '2026-03-10 10:30:00', 'UNDER_REVIEW'),
(2,  2,  6,  '2026-03-20', 'Fire Damage',       'Kitchen fire caused extensive damage to ground floor and ceiling.',            '2026-03-20 14:00:00', 'UNDER_REVIEW'),
(3,  3,  6,  '2026-04-01', 'Hospitalization',   'Emergency appendicitis surgery. Admitted for 5 days.',                        '2026-04-01 09:00:00', 'APPROVED'),
(4,  1,  6,  '2026-02-14', 'Theft',             'Vehicle stolen from parking lot overnight. FIR registered.',                  '2026-02-15 08:00:00', 'FILED'),
(5,  2,  6,  '2026-01-05', 'Flood Damage',      'Heavy rainfall caused basement flooding. Furniture and appliances damaged.',  '2026-01-06 11:00:00', 'SETTLED'),
(6,  4,  7,  '2026-03-28', 'Accidental Death',  'Policyholder deceased in road accident. Beneficiary filing claim.',           '2026-03-30 16:00:00', 'UNDER_REVIEW'),
(7,  6,  7,  '2026-04-05', 'Burglary',          'House broken into. Valuables and electronics stolen.',                       '2026-04-05 07:00:00', 'FILED'),
(8,  7,  8,  '2026-03-15', 'Hospitalization',   'Cardiac arrest. ICU admission for 10 days.',                                  '2026-03-16 10:00:00', 'APPROVED'),
(9,  8,  8,  '2026-04-10', 'Auto Accident',     'Side collision at intersection. Airbags deployed.',                           '2026-04-10 17:00:00', 'FILED'),
(10, 10, 9,  '2026-02-20', 'Auto Accident',     'Hit a pothole at night. Front axle and tyres damaged.',                      '2026-02-21 09:30:00', 'UNDER_REVIEW'),
(11, 11, 9,  '2026-01-18', 'Hospitalization',   'Fractured leg from sports injury. Surgery and physiotherapy required.',       '2026-01-19 12:00:00', 'SETTLED'),
(12, 12, 9,  '2026-02-28', 'Fire Damage',       'Short circuit caused fire in garage. Two vehicles also affected.',            '2026-02-28 20:00:00', 'UNDER_REVIEW'),
(13, 14, 10, '2026-03-05', 'Critical Illness',  'Diagnosed with cancer stage 2. Treatment started.',                          '2026-03-06 09:00:00', 'APPROVED'),
(14, 15, 10, '2026-04-02', 'Accidental Death',  'Policyholder drowned in swimming accident.',                                  '2026-04-03 14:00:00', 'FILED'),
(15, 16, 10, '2026-04-08', 'Theft',             'Car stolen from office parking. No CCTV coverage.',                          '2026-04-08 19:00:00', 'FILED'),
(16, 17, 6,  '2026-01-25', 'Flood Damage',      'Roof collapsed due to heavy snowfall. Interior fully damaged.',               '2026-01-26 09:00:00', 'SETTLED'),
(17, 18, 7,  '2026-03-22', 'Auto Accident',     'Truck reversed into parked car. Significant rear damage.',                    '2026-03-22 14:00:00', 'UNDER_REVIEW'),
(18, 19, 8,  '2026-02-10', 'Hospitalization',   'Maternity: Delivery and post-natal care.',                                   '2026-02-11 08:00:00', 'APPROVED'),
(19, 9,  8,  '2026-03-18', 'Accidental Death',  'Policyholder died in industrial accident at work.',                          '2026-03-19 10:00:00', 'UNDER_REVIEW'),
(20, 3,  6,  '2026-04-15', 'Hospitalization',   'Knee replacement surgery. Pre-approved procedure.',                          '2026-04-15 07:00:00', 'FILED'),
(21, 6,  7,  '2026-03-30', 'Fire Damage',       'Electrical fire in living room. Sofa and carpet destroyed.',                 '2026-03-30 22:00:00', 'FILED'),
(22, 8,  8,  '2026-04-12', 'Auto Accident',     'Collision with animal on highway. Bumper and bonnet damaged.',               '2026-04-12 05:00:00', 'FILED'),
(23, 7,  8,  '2026-04-18', 'Hospitalization',   'Stroke admitted for 7 days. Full recovery expected.',                        '2026-04-18 11:00:00', 'UNDER_REVIEW'),
(24, 19, 9,  '2026-01-10', 'Hospitalization',   'Typhoid with complications. Admitted for 4 days.',                           '2026-01-11 14:00:00', 'SETTLED'),
(25, 16, 10, '2026-02-05', 'Theft',             'Catalytic converter stolen from vehicle.',                                   '2026-02-05 06:00:00', 'FILED');

INSERT IGNORE INTO claim_documents (doc_id, claim_id, document_type, file_uri, original_file_name, file_size, file_type, uploaded_date, verification_status) VALUES
(1,  1,  'PHOTO_DAMAGE',  'https://storage.example.com/claims/1/bumper-damage.jpg',     'bumper-damage.jpg',      245678,  'image/jpeg', '2026-03-10 11:00:00', 'VERIFIED'),
(2,  1,  'POLICE_REPORT', 'https://storage.example.com/claims/1/fir-001.pdf',           'fir-001.pdf',            128456,  'application/pdf', '2026-03-11 09:30:00', 'VERIFIED'),
(3,  2,  'PHOTO_DAMAGE',  'https://storage.example.com/claims/2/kitchen-fire.jpg',     'kitchen-fire.jpg',       512345,  'image/jpeg', '2026-03-20 16:00:00', 'VERIFIED'),
(4,  3,  'MEDICAL_BILL',  'https://storage.example.com/claims/3/hospital-bill.pdf',    'hospital-bill.pdf',      189234,  'application/pdf', '2026-04-02 11:00:00', 'VERIFIED'),
(5,  3,  'DISCHARGE_SUMMARY', 'https://storage.example.com/claims/3/discharge.pdf',    'discharge.pdf',          76543,   'application/pdf', '2026-04-02 11:30:00', 'VERIFIED'),
(6,  4,  'POLICE_REPORT', 'https://storage.example.com/claims/4/theft-fir.pdf',        'theft-fir.pdf',          145623,  'application/pdf', '2026-02-15 09:00:00', 'PENDING'),
(7,  5,  'PHOTO_DAMAGE',  'https://storage.example.com/claims/5/flood.jpg',            'flood.jpg',              678234,  'image/jpeg', '2026-01-06 12:00:00', 'VERIFIED'),
(8,  6,  'DEATH_CERT',    'https://storage.example.com/claims/6/death-certificate.pdf','death-certificate.pdf',   89234,   'application/pdf', '2026-03-30 17:00:00', 'PENDING'),
(9,  7,  'POLICE_REPORT', 'https://storage.example.com/claims/7/burglary-fir.pdf',     'burglary-fir.pdf',       176432,  'application/pdf', '2026-04-05 08:00:00', 'PENDING'),
(10, 8,  'MEDICAL_BILL',  'https://storage.example.com/claims/8/icu-bills.pdf',        'icu-bills.pdf',          234567,  'application/pdf', '2026-03-17 09:00:00', 'VERIFIED');
