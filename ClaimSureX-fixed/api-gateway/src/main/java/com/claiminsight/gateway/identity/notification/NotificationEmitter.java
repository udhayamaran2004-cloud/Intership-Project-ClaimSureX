package com.claiminsight.gateway.identity.notification;

import com.claiminsight.gateway.identity.model.Role;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * No-op stub for ClaimSureX.
 *
 * <p>The original implementation (from ClaimInsight360) called bespoke
 * NotificationService endpoints (/users/sync, /dispatch) that don't exist in
 * ClaimSureX's NotificationService. Rather than introduce an outbound contract
 * that would require changing the notification service, we keep the emit
 * methods present (so AuthService doesn't need any signature changes) but make
 * each one a logged no-op.
 *
 * <p>If you want post-registration notifications later, replace these methods
 * with WebClient calls to ClaimSureX's POST /api/notifications endpoint.
 */
@Slf4j
@Component
public class NotificationEmitter {

    public void emitUserSync(Long userId, String name, String email, Role role) {
        log.debug("[noop] emitUserSync userId={} role={}", userId, role);
    }

    public void emitUserRegistered(String username, String role) {
        log.debug("[noop] emitUserRegistered username={} role={}", username, role);
    }

    public void emitDisabledAccountLogin(String identifier) {
        log.debug("[noop] emitDisabledAccountLogin identifier={}", identifier);
    }
}
