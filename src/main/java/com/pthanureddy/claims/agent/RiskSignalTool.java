package com.pthanureddy.claims.agent;

import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class RiskSignalTool {
  private static final Set<String> HIGH_RISK_TERMS =
      Set.of("explosion", "fatality", "pollution", "fraud", "sanction", "multiple sites");
  private static final Set<String> MISSING_DOCUMENT_TERMS =
      Set.of("missing invoice", "missing report", "documents pending", "unknown amount");

  public RiskSignals scan(String description) {
    String normalized = description == null ? "" : description.toLowerCase(Locale.ROOT);
    Set<String> highRisk = matches(normalized, HIGH_RISK_TERMS);
    Set<String> missingDocuments = matches(normalized, MISSING_DOCUMENT_TERMS);
    return new RiskSignals(highRisk, missingDocuments);
  }

  private Set<String> matches(String input, Set<String> candidates) {
    Set<String> matches = new LinkedHashSet<>();
    candidates.stream().filter(input::contains).sorted().forEach(matches::add);
    return Set.copyOf(matches);
  }

  public record RiskSignals(Set<String> highRiskTerms, Set<String> missingDocumentTerms) {
    public RiskSignals {
      highRiskTerms = Set.copyOf(highRiskTerms);
      missingDocumentTerms = Set.copyOf(missingDocumentTerms);
    }
  }
}
