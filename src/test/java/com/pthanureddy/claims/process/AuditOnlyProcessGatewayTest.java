package com.pthanureddy.claims.process;

import static org.assertj.core.api.Assertions.assertThat;

import com.pthanureddy.claims.application.ClaimView;
import com.pthanureddy.claims.domain.ClaimStatus;
import com.pthanureddy.claims.domain.LossType;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class AuditOnlyProcessGatewayTest {
  @Test
  void createsOfflineReference() {
    assertThat(new AuditOnlyProcessGateway().start(view())).isEqualTo("offline:CLM-1");
  }

  private ClaimView view() {
    return new ClaimView(
        UUID.randomUUID(),
        "CLM-1",
        "POL-ABC123",
        "Example Industries",
        LossType.FIRE,
        new BigDecimal("100"),
        "EUR",
        "A documented fire loss",
        ClaimStatus.TRIAGE_PENDING,
        null,
        null,
        Instant.EPOCH,
        Instant.EPOCH);
  }
}
