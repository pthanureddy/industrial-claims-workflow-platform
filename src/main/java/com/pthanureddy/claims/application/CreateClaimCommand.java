package com.pthanureddy.claims.application;

import com.pthanureddy.claims.domain.LossType;
import java.math.BigDecimal;

public record CreateClaimCommand(
    String policyNumber,
    String insuredName,
    LossType lossType,
    BigDecimal reportedAmount,
    String currency,
    String description) {}
