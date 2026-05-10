package com.claiminsight.gateway.identity.model;

/**
 * Roles available in the ClaimSureX platform.
 *
 * ROLE_ADMIN         – Configures system, manages users, full access.
 * ROLE_MANAGER       – Approves/rejects decisions, ensures compliance, oversees analytics.
 * ROLE_AGENT         – Assists with claim initiation and policy management.
 * ROLE_ADJUSTER      – Investigates claims, requests assessments, processes settlements.
 * ROLE_INVESTIGATOR  – Performs physical verification, fraud checks, KYC/AML compliance.
 * ROLE_CUSTOMER      – Submits FNOL, tracks claim status, views own policies.
 */
public enum Role {
    ROLE_ADMIN,
    ROLE_MANAGER,
    ROLE_AGENT,
    ROLE_ADJUSTER,
    ROLE_INVESTIGATOR,
    ROLE_CUSTOMER
}
