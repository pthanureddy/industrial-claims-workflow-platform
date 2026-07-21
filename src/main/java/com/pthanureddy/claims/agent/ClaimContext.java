package com.pthanureddy.claims.agent;

import com.pthanureddy.claims.domain.LossType;
import java.math.BigDecimal;

public record ClaimContext(
    String claimNumber,
    String policyNumber,
    LossType lossType,
    BigDecimal reportedAmount,
    String currency,
    String description) {}
