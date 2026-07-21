package com.pthanureddy.claims.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.pthanureddy.claims.agent.ClaimTriageAgent;
import com.pthanureddy.claims.domain.ClaimRepository;
import com.pthanureddy.claims.domain.ClaimStatus;
import com.pthanureddy.claims.domain.IndustrialClaim;
import com.pthanureddy.claims.domain.LossType;
import com.pthanureddy.claims.domain.TriageAssessment;
import com.pthanureddy.claims.domain.TriageRoute;
import com.pthanureddy.claims.process.ProcessGateway;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ClaimApplicationServiceTest {
  private static final Instant NOW = Instant.parse("2026-07-21T10:00:00Z");
  private ClaimRepository repository;
  private ClaimTriageAgent agent;
  private ProcessGateway processGateway;
  private ClaimApplicationService service;

  @BeforeEach
  void setUp() {
    repository = mock(ClaimRepository.class);
    agent = mock(ClaimTriageAgent.class);
    processGateway = mock(ProcessGateway.class);
    when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
    service =
        new ClaimApplicationService(
            repository, agent, processGateway, Clock.fixed(NOW, ZoneOffset.UTC));
  }

  @Test
  void createsClaimAndStartsWorkflow() {
    ClaimView created = service.create(command());
    assertThat(created.claimNumber()).isEqualTo("CLM-20260721-0001");
    assertThat(created.status()).isEqualTo(ClaimStatus.TRIAGE_PENDING);
    assertThat(created.currency()).isEqualTo("EUR");
    verify(repository).save(any(IndustrialClaim.class));
    verify(processGateway).start(created);
  }

  @Test
  void usesMonotonicSequenceForClaimsCreatedAtSameTime() {
    assertThat(service.create(command()).claimNumber()).endsWith("0001");
    assertThat(service.create(command()).claimNumber()).endsWith("0002");
  }

  @Test
  void rejectsGeneratedDuplicateBeforeSave() {
    when(repository.existsByClaimNumber("CLM-20260721-0001")).thenReturn(true);
    assertThatThrownBy(() -> service.create(command()))
        .isInstanceOf(DuplicateClaimException.class)
        .hasMessageContaining("CLM-20260721-0001");
    verify(repository, never()).save(any());
    verify(processGateway, never()).start(any());
  }

  @Test
  void listsClaimsInRepositoryOrder() {
    when(repository.findAllByOrderByCreatedAtDesc())
        .thenReturn(List.of(entity("CLM-2"), entity("CLM-1")));
    assertThat(service.list()).extracting(ClaimView::claimNumber).containsExactly("CLM-2", "CLM-1");
  }

  @Test
  void getsClaimByNumber() {
    when(repository.findByClaimNumber("CLM-1")).thenReturn(Optional.of(entity("CLM-1")));
    assertThat(service.get("CLM-1").claimNumber()).isEqualTo("CLM-1");
  }

  @Test
  void throwsForUnknownClaim() {
    when(repository.findByClaimNumber("missing")).thenReturn(Optional.empty());
    assertThatThrownBy(() -> service.get("missing"))
        .isInstanceOf(ClaimNotFoundException.class)
        .hasMessageContaining("missing");
  }

  @Test
  void triagesAndPersistsAssessment() {
    IndustrialClaim entity = entity("CLM-1");
    var assessment =
        new TriageAssessment(TriageRoute.EXPERT_REVIEW, 80, true, List.of("large"), List.of());
    when(repository.findByClaimNumber("CLM-1")).thenReturn(Optional.of(entity));
    when(agent.assess(any())).thenReturn(assessment);
    assertThat(service.triage("CLM-1")).isSameAs(assessment);
    assertThat(entity.getStatus()).isEqualTo(ClaimStatus.EXPERT_REVIEW);
    assertThat(entity.getRiskScore()).isEqualTo(80);
    verify(repository).save(entity);
  }

  private CreateClaimCommand command() {
    return new CreateClaimCommand(
        "POL-ABC123",
        "Example Industries",
        LossType.FIRE,
        new BigDecimal("125000"),
        "eur",
        "A documented industrial fire loss");
  }

  private IndustrialClaim entity(String number) {
    return new IndustrialClaim(
        number,
        "POL-ABC123",
        "Example Industries",
        LossType.FIRE,
        new BigDecimal("125000"),
        "EUR",
        "A documented industrial fire loss",
        NOW);
  }
}
