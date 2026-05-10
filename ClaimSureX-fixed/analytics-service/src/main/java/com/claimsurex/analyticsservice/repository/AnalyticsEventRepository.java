package com.claimsurex.analyticsservice.repository;

import com.claimsurex.analyticsservice.entity.AnalyticsEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnalyticsEventRepository extends JpaRepository<AnalyticsEvent, Long> {
    List<AnalyticsEvent> findByClaimId(Long claimId);
    List<AnalyticsEvent> findByEventType(String eventType);
}

