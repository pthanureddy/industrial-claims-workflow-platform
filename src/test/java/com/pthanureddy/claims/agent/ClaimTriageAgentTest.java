package com.pthanureddy.claims.agent;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.pthanureddy.claims.domain.LossType;
import com.pthanureddy.claims.domain.TriageRoute;
import java.math.BigDecimal;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ClaimTriageAgentTest {
  private PolicyLookupTool policies;
  private RiskSignalTool risks;
  private ClaimTriageAgent agent;

  @BeforeEach
  void setUp() {
    policies = new PolicyLookupTool();
    risks = new RiskSignalTool();
    agent = new DeterministicClaimTriageAgent(policies, risks);
  }

  @Test
  void fastTracksLowRiskClaim() {
    var result = assess("POL-ABC123", "50000", "Contained equipment damage with report");
    assertThat(result.route()).isEqualTo(TriageRoute.FAST_TRACK);
    assertThat(result.riskScore()).isEqualTo(20);
    assertThat(result.humanReviewRequired()).isFalse();
    assertThat(result.toolTrace())
        .extracting("tool")
        .containsExactly("policy-lookup", "risk-signal-scan");
  }

  @Test
  void routesLargeLossToExpert() {
    var result = assess("POL-ABC123", "250000", "Machinery breakdown with report");
    assertThat(result.route()).isEqualTo(TriageRoute.EXPERT_REVIEW);
    assertThat(result.riskScore()).isEqualTo(80);
    assertThat(result.reasons()).anyMatch(reason -> reason.contains("threshold"));
  }

  @Test
  void routesHighRiskSignalToExpert() {
    var result = assess("POL-ABC123", "75000", "Explosion and pollution across multiple sites");
    assertThat(result.route()).isEqualTo(TriageRoute.EXPERT_REVIEW);
    assertThat(result.riskScore()).isEqualTo(85);
    assertThat(result.reasons().get(0)).contains("explosion");
  }

  @Test
  void requestsMissingDocumentsBeforeRiskRouting() {
    var result = assess("POL-ABC123", "500000", "Documents pending and missing report");
    assertThat(result.route()).isEqualTo(TriageRoute.DOCUMENTS_REQUIRED);
    assertThat(result.riskScore()).isEqualTo(65);
  }

  @Test
  void routesUnconfirmedPolicyToException() {
    var result = assess("UNKNOWN", "50000", "Contained equipment damage");
    assertThat(result.route()).isEqualTo(TriageRoute.POLICY_EXCEPTION);
    assertThat(result.riskScore()).isEqualTo(100);
  }

  @Test
  void rejectsNullContext() {
    assertThatThrownBy(() -> agent.assess(null)).isInstanceOf(NullPointerException.class);
  }

  @Test
  void policyToolRecognizesActiveAndInvalidPatterns() {
    assertThat(policies.lookup(" pol-abc123 ").active()).isTrue();
    assertThat(policies.lookup("POL-ABC000000").active()).isFalse();
    assertThat(policies.lookup(null).status()).isEqualTo("NOT_CONFIRMED");
  }

  @Test
  void riskToolReturnsSortedImmutableMatches() {
    var result = risks.scan("Fraud after explosion; missing invoice and documents pending");
    assertThat(result.highRiskTerms()).containsExactlyInAnyOrder("fraud", "explosion");
    assertThat(result.missingDocumentTerms())
        .containsExactlyInAnyOrder("missing invoice", "documents pending");
    assertThatThrownBy(() -> result.highRiskTerms().add("new"))
        .isInstanceOf(UnsupportedOperationException.class);
    assertThat(risks.scan(null).highRiskTerms()).isEqualTo(Set.of());
  }

  private com.pthanureddy.claims.domain.TriageAssessment assess(
      String policy, String amount, String description) {
    return agent.assess(
        new ClaimContext(
            "CLM-1", policy, LossType.FIRE, new BigDecimal(amount), "EUR", description));
  }
}
