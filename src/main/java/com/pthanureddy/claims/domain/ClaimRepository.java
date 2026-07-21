package com.pthanureddy.claims.domain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClaimRepository extends JpaRepository<IndustrialClaim, UUID> {
  Optional<IndustrialClaim> findByClaimNumber(String claimNumber);

  boolean existsByClaimNumber(String claimNumber);

  List<IndustrialClaim> findAllByOrderByCreatedAtDesc();
}
