-- ============================================================
-- ClaimSureX API Gateway — gateway_users + audit_logs seed
-- Database: claimsurex_gateway
-- ============================================================
-- Pre-seeded users so the system is usable on first boot without
-- having to register through Postman first.
--
-- Login credentials:
--   admin        / Admin@123       (ROLE_ADMIN)
--   manager      / Manager@123     (ROLE_MANAGER)
--   agent        / Agent@123       (ROLE_AGENT)
--   adjuster     / Adjuster@123    (ROLE_ADJUSTER)
--   investigator / Invest@123      (ROLE_INVESTIGATOR)
--   customer     / Customer@123    (ROLE_CUSTOMER) ← test customer (id=6)
--   sarah_c      / Welcome@123     (ROLE_CUSTOMER)
--   rahul_p      / Welcome@123     (ROLE_CUSTOMER)
--   priya_m      / Welcome@123     (ROLE_CUSTOMER)
--   james_w      / Welcome@123     (ROLE_CUSTOMER)
--
-- All passwords are BCrypt-hashed with strength 10 ($2b$10$ prefix).
-- BCryptPasswordEncoder.matches() accepts both $2a$ and $2b$ variants.
-- ============================================================

INSERT IGNORE INTO gateway_users (id, username, name, email, phone, password, role, enabled, created_at, updated_at) VALUES
(1,  'admin',        'System Administrator', 'admin@claimsurex.test',        '+1 555 0001', '$2b$10$jYX8dLY751SB8Q/qjuZ23eTFChGjKIjp7v83vnM6GqA1SQzxoi1kq', 'ROLE_ADMIN',        true, NOW(), NOW()),
(2,  'manager',      'Claims Manager',       'manager@claimsurex.test',      '+1 555 0002', '$2b$10$iZIAD2YtZX9taXmAW61dIOK0Mk2Do5F4M/QUty.5EdVBE/vYnBr0G', 'ROLE_MANAGER',      true, NOW(), NOW()),
(3,  'agent',        'Insurance Agent',      'agent@claimsurex.test',        '+1 555 0003', '$2b$10$T0Ndru5vVxWMqoKojzmGz.mtKsb6IOzauAE5U1qosY7C7NhgOFMhK', 'ROLE_AGENT',        true, NOW(), NOW()),
(4,  'adjuster',     'Claims Adjuster',      'adjuster@claimsurex.test',     '+1 555 0004', '$2b$10$bqTuhQkkCyfB4szFGPgkOOwl5oCQpuUj7XuJJttV3fO7yMhJaUKnO', 'ROLE_ADJUSTER',     true, NOW(), NOW()),
(5,  'investigator', 'Field Investigator',   'investigator@claimsurex.test', '+1 555 0005', '$2b$10$qZjFAgFG9TqacoHP6luvk.4g5YunIuNXE3fBRrmOw6TgxBE/DLlma', 'ROLE_INVESTIGATOR', true, NOW(), NOW()),
(6,  'customer',     'Test Customer',        'customer@claimsurex.test',     '+1 555 0006', '$2b$10$LvsOnMRkl7S/PEfbtpov9ORPgfwdlARqz0uK3029VTLFaghAIIZMO', 'ROLE_CUSTOMER',     true, NOW(), NOW()),
(7,  'sarah_c',      'Sarah Connor',         'sarah.c@claimsurex.test',      '+1 555 0007', '$2b$10$kBNqsGrtHIQbKwGT4RzAD.gllog.4ABDQWKBJDGNq.W3rXQu4/sD.', 'ROLE_CUSTOMER',     true, NOW(), NOW()),
(8,  'rahul_p',      'Rahul Patel',          'rahul.p@claimsurex.test',      '+91 98201 22345', '$2b$10$Th1RgEGnoxeRLhaChUYofOvDX7tbVvXaiSzLQ68L8C3.hAod.lKve', 'ROLE_CUSTOMER', true, NOW(), NOW()),
(9,  'priya_m',      'Priya Menon',          'priya.m@claimsurex.test',      '+91 98765 43210', '$2b$10$brBvTISt.YsTr5XFDkLKTOQcwfDfT3S9vo9ZvoB7LmJ5W5OtgJ1rq', 'ROLE_CUSTOMER', true, NOW(), NOW()),
(10, 'james_w',      'James Wilson',         'james.w@claimsurex.test',      '+44 7700 900123', '$2b$10$okV0BYTLlVwE4CXDGrCAtO67kRGAxFDIBFKyQOPU689cuJ84bQX6a', 'ROLE_CUSTOMER',  true, NOW(), NOW());

-- ============================================================
-- Sample audit log entries (the gateway also writes these
-- automatically on /api/auth/login + /api/auth/register).
-- Columns: audit_id (PK), user_id, username, action, resource, timestamp, metadata
-- ============================================================
INSERT IGNORE INTO audit_logs (audit_id, user_id, username, action, resource, timestamp, metadata) VALUES
(1, 1, 'admin',        'SYSTEM_INIT',    '/system/seed',                 NOW(),                 '{"source":"data.sql"}'),
(2, 2, 'manager',      'LOGIN_SUCCESS',  '/api/auth/login',              '2026-04-25 09:00:00', NULL),
(3, 4, 'adjuster',     'API_ACCESS',     '/api/assessments/claim/1',     '2026-04-25 10:15:00', '{"method":"GET","status":200}'),
(4, 5, 'investigator', 'API_ACCESS',     '/api/fraud-checks/claim/4',    '2026-04-25 11:30:00', '{"method":"GET","status":200}'),
(5, 6, 'customer',     'LOGIN_SUCCESS',  '/api/auth/login',              '2026-04-26 08:30:00', NULL),
(6, 7, 'sarah_c',      'LOGIN_SUCCESS',  '/api/auth/login',              '2026-04-26 12:45:00', NULL),
(7, 3, 'agent',        'API_ACCESS',     '/api/policies',                '2026-04-26 14:00:00', '{"method":"POST","status":201}');
