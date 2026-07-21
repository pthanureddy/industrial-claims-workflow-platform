package com.pthanureddy.claims.agent;

import org.springframework.stereotype.Component;

@Component
public class PolicyLookupTool {
  public PolicyResult lookup(String policyNumber) {
    String normalized = policyNumber == null ? "" : policyNumber.trim().toUpperCase();
    boolean active = normalized.matches("POL-[A-Z0-9]{6,12}") && !normalized.endsWith("000000");
    return new PolicyResult(active, active ? "ACTIVE" : "NOT_CONFIRMED");
  }

  public record PolicyResult(boolean active, String status) {}
}
