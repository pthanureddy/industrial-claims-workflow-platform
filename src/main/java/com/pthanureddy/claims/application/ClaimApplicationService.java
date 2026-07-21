package com.pthanureddy.claims.application;

import com.pthanureddy.claims.agent.ClaimContext;
import com.pthanureddy.claims.agent.ClaimTriageAgent;
import com.pthanureddy.claims.domain.ClaimRepository;
import com.pthanureddy.claims.domain.IndustrialClaim;
import com.pthanureddy.claims.domain.TriageAssessment;
import com.pthanureddy.claims.process.ProcessGateway;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ClaimApplicationService implements ClaimUseCases {
  private static final DateTimeFormatter CLAIM_DATE =
      DateTimeFormatter.ofPattern("yyyyMMdd").withZone(ZoneOffset.UTC);

  private final ClaimRepository repository;
  private final ClaimTriageAgent triageAgent;
  private final ProcessGateway processGateway;
  private final Clock clock;
  private final AtomicInteger sequence = new AtomicInteger(1);

  public ClaimApplicationService(
      ClaimRepository repository,
      ClaimTriageAgent triageAgent,
      ProcessGateway processGateway,
      Clock clock) {
    this.repository = repository;
    this.triageAgent = triageAgent;
    this.processGateway = processGateway;
    this.clock = clock;
  }

  @Override
  public ClaimView create(CreateClaimCommand command) {
    Instant now = clock.instant();
    String claimNumber = nextClaimNumber(now);
    if (repository.existsByClaimNumber(claimNumber)) {
      throw new DuplicateClaimException(claimNumber);
    }
    var claim =
        new IndustrialClaim(
            claimNumber,
            command.policyNumber(),
            command.insuredName(),
            command.lossType(),
            command.reportedAmount(),
            command.currency(),
            command.description(),
            now);
    claim.markTriagePending(now);
    ClaimView saved = toView(repository.save(claim));
    processGateway.start(saved);
    return saved;
  }

  @Override
  @Transactional(readOnly = true)
  public List<ClaimView> list() {
    return repository.findAllByOrderByCreatedAtDesc().stream().map(this::toView).toList();
  }

  @Override
  @Transactional(readOnly = true)
  public ClaimView get(String claimNumber) {
    return toView(find(claimNumber));
  }

  @Override
  public TriageAssessment triage(String claimNumber) {
    IndustrialClaim claim = find(claimNumber);
    var context =
        new ClaimContext(
            claim.getClaimNumber(),
            claim.getPolicyNumber(),
            claim.getLossType(),
            claim.getReportedAmount(),
            claim.getCurrency(),
            claim.getDescription());
    TriageAssessment assessment = triageAgent.assess(context);
    claim.applyAssessment(assessment, clock.instant());
    repository.save(claim);
    return assessment;
  }

  private IndustrialClaim find(String claimNumber) {
    return repository
        .findByClaimNumber(claimNumber)
        .orElseThrow(() -> new ClaimNotFoundException(claimNumber));
  }

  private String nextClaimNumber(Instant now) {
    return "CLM-"
        + CLAIM_DATE.format(now)
        + "-"
        + String.format("%04d", sequence.getAndIncrement());
  }

  private ClaimView toView(IndustrialClaim claim) {
    return new ClaimView(
        claim.getId(),
        claim.getClaimNumber(),
        claim.getPolicyNumber(),
        claim.getInsuredName(),
        claim.getLossType(),
        claim.getReportedAmount(),
        claim.getCurrency(),
        claim.getDescription(),
        claim.getStatus(),
        claim.getTriageRoute(),
        claim.getRiskScore(),
        claim.getCreatedAt(),
        claim.getUpdatedAt());
  }
}
