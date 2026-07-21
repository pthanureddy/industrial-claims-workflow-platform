package com.pthanureddy.claims.process;

import com.pthanureddy.claims.agent.PolicyLookupTool;
import com.pthanureddy.claims.application.ClaimUseCases;
import io.camunda.client.annotation.JobWorker;
import io.camunda.client.annotation.Variable;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class ClaimWorkflowWorkers {
  private final PolicyLookupTool policyLookup;
  private final ClaimUseCases claims;

  public ClaimWorkflowWorkers(PolicyLookupTool policyLookup, ClaimUseCases claims) {
    this.policyLookup = policyLookup;
    this.claims = claims;
  }

  @JobWorker(type = "validate-policy")
  public Map<String, Object> validatePolicy(@Variable(name = "policyNumber") String policyNumber) {
    var result = policyLookup.lookup(policyNumber);
    return Map.of("policyValid", result.active(), "policyStatus", result.status());
  }

  @JobWorker(type = "ai-claim-triage")
  public Map<String, Object> triage(@Variable(name = "claimNumber") String claimNumber) {
    var assessment = claims.triage(claimNumber);
    return Map.of(
        "triageRoute",
        assessment.route().name(),
        "riskScore",
        assessment.riskScore(),
        "humanReviewRequired",
        assessment.humanReviewRequired(),
        "triageReasons",
        assessment.reasons());
  }

  @JobWorker(type = "record-decision")
  public Map<String, Object> recordDecision(
      @Variable(name = "claimNumber") String claimNumber,
      @Variable(name = "triageRoute") String triageRoute) {
    return Map.of("decisionRecorded", true, "decisionReference", claimNumber + ":" + triageRoute);
  }
}
