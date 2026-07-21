package com.pthanureddy.claims.agent;

import com.pthanureddy.claims.domain.TriageAssessment;

public interface ClaimTriageAgent {
  TriageAssessment assess(ClaimContext context);
}
