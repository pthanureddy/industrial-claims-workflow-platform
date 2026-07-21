package com.pthanureddy.claims.api;

import com.pthanureddy.claims.application.CreateClaimCommand;
import com.pthanureddy.claims.domain.LossType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record CreateClaimRequest(
    @NotBlank @Size(max = 40) String policyNumber,
    @NotBlank @Size(max = 160) String insuredName,
    @NotNull LossType lossType,
    @NotNull @DecimalMin(value = "0.01") BigDecimal reportedAmount,
    @NotBlank @Pattern(regexp = "[A-Za-z]{3}") String currency,
    @NotBlank @Size(min = 10, max = 2000) String description) {
  CreateClaimCommand toCommand() {
    return new CreateClaimCommand(
        policyNumber, insuredName, lossType, reportedAmount, currency, description);
  }
}
