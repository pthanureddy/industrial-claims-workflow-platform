package com.pthanureddy.claims.agent;

import com.pthanureddy.claims.domain.ToolCall;
import com.pthanureddy.claims.domain.TriageAssessment;
import com.pthanureddy.claims.domain.TriageRoute;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Component;

@Component
public class DeterministicClaimTriageAgent implements ClaimTriageAgent {
  private static final BigDecimal EXPERT_REVIEW_THRESHOLD = new BigDecimal("250000");

  private final PolicyLookupTool policyLookup;
  private final RiskSignalTool riskSignalTool;

  public DeterministicClaimTriageAgent(
      PolicyLookupTool policyLookup, RiskSignalTool riskSignalTool) {
    this.policyLookup = policyLookup;
    this.riskSignalTool = riskSignalTool;
  }

  @Override
  public TriageAssessment assess(ClaimContext context) {
    Objects.requireNonNull(context, "context");
    List<ToolCall> trace = new ArrayList<>();
    var policy = policyLookup.lookup(context.policyNumber());
    trace.add(new ToolCall("policy-lookup", context.policyNumber(), policy.status()));

    var signals = riskSignalTool.scan(context.description());
    trace.add(
        new ToolCall(
            "risk-signal-scan",
            context.claimNumber(),
            "highRisk="
                + signals.highRiskTerms()
                + ", missingDocuments="
                + signals.missingDocumentTerms()));

    if (!policy.active()) {
      return assessment(
          TriageRoute.POLICY_EXCEPTION,
          100,
          true,
          "Policy could not be confirmed as active",
          trace);
    }
    if (!signals.missingDocumentTerms().isEmpty()) {
      return assessment(
          TriageRoute.DOCUMENTS_REQUIRED, 65, true, "Required claim evidence is incomplete", trace);
    }

    boolean largeLoss = context.reportedAmount().compareTo(EXPERT_REVIEW_THRESHOLD) >= 0;
    if (largeLoss || !signals.highRiskTerms().isEmpty()) {
      int score = Math.min(95, 70 + signals.highRiskTerms().size() * 5 + (largeLoss ? 10 : 0));
      List<String> reasons = new ArrayList<>();
      if (largeLoss) {
        reasons.add("Reported amount meets the expert-review threshold");
      }
      if (!signals.highRiskTerms().isEmpty()) {
        reasons.add("High-risk indicators: " + String.join(", ", signals.highRiskTerms()));
      }
      return new TriageAssessment(TriageRoute.EXPERT_REVIEW, score, true, reasons, trace);
    }
    return assessment(
        TriageRoute.FAST_TRACK,
        20,
        false,
        "Active policy and no high-risk indicators detected",
        trace);
  }

  private TriageAssessment assessment(
      TriageRoute route, int riskScore, boolean humanReview, String reason, List<ToolCall> trace) {
    return new TriageAssessment(route, riskScore, humanReview, List.of(reason), trace);
  }
}
