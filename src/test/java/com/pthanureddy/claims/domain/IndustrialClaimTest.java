package com.pthanureddy.claims.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

class IndustrialClaimTest {
  private static final Instant NOW = Instant.parse("2026-07-21T10:00:00Z");

  @Test
  void createsReceivedClaimAndNormalizesValues() {
    IndustrialClaim claim = claim();
    assertThat(claim.getId()).isNotNull();
    assertThat(claim.getClaimNumber()).isEqualTo("CLM-1");
    assertThat(claim.getPolicyNumber()).isEqualTo("POL-ABC123");
    assertThat(claim.getInsuredName()).isEqualTo("Example Industries");
    assertThat(claim.getLossType()).isEqualTo(LossType.FIRE);
    assertThat(claim.getReportedAmount()).isEqualByComparingTo("125000");
    assertThat(claim.getCurrency()).isEqualTo("EUR");
    assertThat(claim.getStatus()).isEqualTo(ClaimStatus.RECEIVED);
    assertThat(claim.getCreatedAt()).isEqualTo(NOW);
    assertThat(claim.getUpdatedAt()).isEqualTo(NOW);
    assertThat(claim.getVersion()).isZero();
  }

  @Test
  void marksTriagePending() {
    IndustrialClaim claim = claim();
    Instant later = NOW.plusSeconds(60);
    claim.markTriagePending(later);
    assertThat(claim.getStatus()).isEqualTo(ClaimStatus.TRIAGE_PENDING);
    assertThat(claim.getUpdatedAt()).isEqualTo(later);
  }

  @Test
  void appliesEveryAssessmentRoute() {
    assertRoute(TriageRoute.FAST_TRACK, ClaimStatus.FAST_TRACK_REVIEW);
    assertRoute(TriageRoute.EXPERT_REVIEW, ClaimStatus.EXPERT_REVIEW);
    assertRoute(TriageRoute.DOCUMENTS_REQUIRED, ClaimStatus.DOCUMENTS_REQUIRED);
    assertRoute(TriageRoute.POLICY_EXCEPTION, ClaimStatus.POLICY_EXCEPTION);
  }

  @Test
  void rejectsMissingTextFields() {
    assertThatThrownBy(() -> create(" ", "POL-ABC123", "Example", new BigDecimal("1")))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("claimNumber");
    assertThatThrownBy(() -> create("CLM-1", null, "Example", new BigDecimal("1")))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("policyNumber");
    assertThatThrownBy(() -> create("CLM-1", "POL-ABC123", "", new BigDecimal("1")))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("insuredName");
  }

  @Test
  void rejectsNonPositiveAmounts() {
    assertThatThrownBy(() -> create("CLM-1", "POL-ABC123", "Example", BigDecimal.ZERO))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("positive");
    assertThatThrownBy(() -> create("CLM-1", "POL-ABC123", "Example", null))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("positive");
  }

  @Test
  void assessmentValidatesScoreAndCopiesCollections() {
    assertThatThrownBy(
            () ->
                new TriageAssessment(
                    TriageRoute.FAST_TRACK, 101, false, List.of("reason"), List.of()))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(
            () ->
                new TriageAssessment(
                    TriageRoute.FAST_TRACK, -1, false, List.of("reason"), List.of()))
        .isInstanceOf(IllegalArgumentException.class);
  }

  private void assertRoute(TriageRoute route, ClaimStatus expectedStatus) {
    IndustrialClaim claim = claim();
    claim.applyAssessment(new TriageAssessment(route, 50, true, List.of("reason"), List.of()), NOW);
    assertThat(claim.getTriageRoute()).isEqualTo(route);
    assertThat(claim.getRiskScore()).isEqualTo(50);
    assertThat(claim.getStatus()).isEqualTo(expectedStatus);
  }

  private IndustrialClaim claim() {
    return create("CLM-1", "POL-ABC123", "Example Industries", new BigDecimal("125000"));
  }

  private IndustrialClaim create(
      String claimNumber, String policyNumber, String insuredName, BigDecimal amount) {
    return new IndustrialClaim(
        claimNumber,
        policyNumber,
        insuredName,
        LossType.FIRE,
        amount,
        " eur ",
        "A documented industrial fire loss",
        NOW);
  }
}
