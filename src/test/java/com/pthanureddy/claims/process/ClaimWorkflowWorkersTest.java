package com.pthanureddy.claims.process;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.pthanureddy.claims.agent.PolicyLookupTool;
import com.pthanureddy.claims.application.ClaimUseCases;
import com.pthanureddy.claims.domain.TriageAssessment;
import com.pthanureddy.claims.domain.TriageRoute;
import java.util.List;
import org.junit.jupiter.api.Test;

class ClaimWorkflowWorkersTest {
  @Test
  void validatesPolicy() {
    ClaimWorkflowWorkers workers = workers(mock(ClaimUseCases.class));
    assertThat(workers.validatePolicy("POL-ABC123"))
        .containsEntry("policyValid", true)
        .containsEntry("policyStatus", "ACTIVE");
    assertThat(workers.validatePolicy("bad")).containsEntry("policyValid", false);
  }

  @Test
  void exposesStructuredTriageVariables() {
    ClaimUseCases claims = mock(ClaimUseCases.class);
    when(claims.triage("CLM-1"))
        .thenReturn(
            new TriageAssessment(
                TriageRoute.EXPERT_REVIEW, 85, true, List.of("high risk"), List.of()));
    assertThat(workers(claims).triage("CLM-1"))
        .containsEntry("triageRoute", "EXPERT_REVIEW")
        .containsEntry("riskScore", 85)
        .containsEntry("humanReviewRequired", true);
  }

  @Test
  void recordsDecisionReference() {
    assertThat(workers(mock(ClaimUseCases.class)).recordDecision("CLM-1", "FAST_TRACK"))
        .containsEntry("decisionRecorded", true)
        .containsEntry("decisionReference", "CLM-1:FAST_TRACK");
  }

  private ClaimWorkflowWorkers workers(ClaimUseCases claims) {
    return new ClaimWorkflowWorkers(new PolicyLookupTool(), claims);
  }
}
