package com.pthanureddy.claims.application;

public class ClaimNotFoundException extends RuntimeException {
  public ClaimNotFoundException(String claimNumber) {
    super("Claim not found: " + claimNumber);
  }
}
