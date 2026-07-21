package com.pthanureddy.claims.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "industrial_claims")
public class IndustrialClaim {
  @Id private UUID id;

  @Column(nullable = false, unique = true, length = 40)
  private String claimNumber;

  @Column(nullable = false, length = 40)
  private String policyNumber;

  @Column(nullable = false, length = 160)
  private String insuredName;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 40)
  private LossType lossType;

  @Column(nullable = false, precision = 19, scale = 2)
  private BigDecimal reportedAmount;

  @Column(nullable = false, length = 3)
  private String currency;

  @Column(nullable = false, length = 2000)
  private String description;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 40)
  private ClaimStatus status;

  @Enumerated(EnumType.STRING)
  @Column(length = 40)
  private TriageRoute triageRoute;

  private Integer riskScore;

  @Column(nullable = false)
  private Instant createdAt;

  @Column(nullable = false)
  private Instant updatedAt;

  @Version private long version;

  protected IndustrialClaim() {}

  public IndustrialClaim(
      String claimNumber,
      String policyNumber,
      String insuredName,
      LossType lossType,
      BigDecimal reportedAmount,
      String currency,
      String description,
      Instant now) {
    this.id = UUID.randomUUID();
    this.claimNumber = requireText(claimNumber, "claimNumber");
    this.policyNumber = requireText(policyNumber, "policyNumber");
    this.insuredName = requireText(insuredName, "insuredName");
    this.lossType = Objects.requireNonNull(lossType, "lossType");
    if (reportedAmount == null || reportedAmount.signum() <= 0) {
      throw new IllegalArgumentException("reportedAmount must be positive");
    }
    this.reportedAmount = reportedAmount;
    this.currency = requireText(currency, "currency").toUpperCase();
    this.description = requireText(description, "description");
    this.status = ClaimStatus.RECEIVED;
    this.createdAt = Objects.requireNonNull(now, "now");
    this.updatedAt = now;
  }

  private static String requireText(String value, String field) {
    if (value == null || value.isBlank()) {
      throw new IllegalArgumentException(field + " is required");
    }
    return value.trim();
  }

  public void markTriagePending(Instant now) {
    status = ClaimStatus.TRIAGE_PENDING;
    updatedAt = Objects.requireNonNull(now, "now");
  }

  public void applyAssessment(TriageAssessment assessment, Instant now) {
    triageRoute = Objects.requireNonNull(assessment, "assessment").route();
    riskScore = assessment.riskScore();
    status =
        switch (assessment.route()) {
          case FAST_TRACK -> ClaimStatus.FAST_TRACK_REVIEW;
          case EXPERT_REVIEW -> ClaimStatus.EXPERT_REVIEW;
          case DOCUMENTS_REQUIRED -> ClaimStatus.DOCUMENTS_REQUIRED;
          case POLICY_EXCEPTION -> ClaimStatus.POLICY_EXCEPTION;
        };
    updatedAt = Objects.requireNonNull(now, "now");
  }

  public UUID getId() {
    return id;
  }

  public String getClaimNumber() {
    return claimNumber;
  }

  public String getPolicyNumber() {
    return policyNumber;
  }

  public String getInsuredName() {
    return insuredName;
  }

  public LossType getLossType() {
    return lossType;
  }

  public BigDecimal getReportedAmount() {
    return reportedAmount;
  }

  public String getCurrency() {
    return currency;
  }

  public String getDescription() {
    return description;
  }

  public ClaimStatus getStatus() {
    return status;
  }

  public TriageRoute getTriageRoute() {
    return triageRoute;
  }

  public Integer getRiskScore() {
    return riskScore;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }

  public Instant getUpdatedAt() {
    return updatedAt;
  }

  public long getVersion() {
    return version;
  }
}
