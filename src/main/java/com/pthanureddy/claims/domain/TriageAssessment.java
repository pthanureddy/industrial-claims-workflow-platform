package com.pthanureddy.claims.domain;

import java.util.List;

public record TriageAssessment(
    TriageRoute route,
    int riskScore,
    boolean humanReviewRequired,
    List<String> reasons,
    List<ToolCall> toolTrace) {
  public TriageAssessment {
    reasons = List.copyOf(reasons);
    toolTrace = List.copyOf(toolTrace);
    if (riskScore < 0 || riskScore > 100) {
      throw new IllegalArgumentException("riskScore must be between 0 and 100");
    }
  }
}
