package com.pthanureddy.claims.application;

public class DuplicateClaimException extends RuntimeException {
  public DuplicateClaimException(String claimNumber) {
    super("Claim already exists: " + claimNumber);
  }
}
