package com.pthanureddy.claims.application;

import com.pthanureddy.claims.domain.ClaimStatus;
import com.pthanureddy.claims.domain.LossType;
import com.pthanureddy.claims.domain.TriageRoute;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ClaimView(
    UUID id,
    String claimNumber,
    String policyNumber,
    String insuredName,
    LossType lossType,
    BigDecimal reportedAmount,
    String currency,
    String description,
    ClaimStatus status,
    TriageRoute triageRoute,
    Integer riskScore,
    Instant createdAt,
    Instant updatedAt) {}
