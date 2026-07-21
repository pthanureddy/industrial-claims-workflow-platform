package com.pthanureddy.claims.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest
class ClaimRepositoryTest {
  @Autowired private ClaimRepository repository;

  @Test
  void storesFindsAndOrdersClaims() {
    repository.save(claim("CLM-1", Instant.parse("2026-07-21T10:00:00Z")));
    repository.save(claim("CLM-2", Instant.parse("2026-07-21T11:00:00Z")));
    assertThat(repository.existsByClaimNumber("CLM-1")).isTrue();
    assertThat(repository.findByClaimNumber("CLM-1")).isPresent();
    assertThat(repository.findAllByOrderByCreatedAtDesc())
        .extracting(IndustrialClaim::getClaimNumber)
        .containsExactly("CLM-2", "CLM-1");
  }

  private IndustrialClaim claim(String number, Instant now) {
    return new IndustrialClaim(
        number,
        "POL-ABC123",
        "Example Industries",
        LossType.FIRE,
        new BigDecimal("125000"),
        "EUR",
        "A documented industrial fire loss",
        now);
  }
}
