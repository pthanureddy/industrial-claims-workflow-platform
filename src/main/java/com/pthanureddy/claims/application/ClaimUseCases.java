package com.pthanureddy.claims.application;

import com.pthanureddy.claims.domain.TriageAssessment;
import java.util.List;

public interface ClaimUseCases {
  ClaimView create(CreateClaimCommand command);

  List<ClaimView> list();

  ClaimView get(String claimNumber);

  TriageAssessment triage(String claimNumber);
}
