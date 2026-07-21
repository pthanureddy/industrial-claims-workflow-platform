package com.pthanureddy.claims.api;

import com.pthanureddy.claims.application.ClaimUseCases;
import com.pthanureddy.claims.application.ClaimView;
import com.pthanureddy.claims.domain.TriageAssessment;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/claims")
public class ClaimController {
  private final ClaimUseCases claims;

  public ClaimController(ClaimUseCases claims) {
    this.claims = claims;
  }

  @PostMapping
  ResponseEntity<ClaimView> create(@Valid @RequestBody CreateClaimRequest request) {
    ClaimView created = claims.create(request.toCommand());
    return ResponseEntity.created(URI.create("/api/v1/claims/" + created.claimNumber()))
        .body(created);
  }

  @GetMapping
  List<ClaimView> list() {
    return claims.list();
  }

  @GetMapping("/{claimNumber}")
  ClaimView get(@PathVariable String claimNumber) {
    return claims.get(claimNumber);
  }

  @PostMapping("/{claimNumber}/triage")
  TriageAssessment triage(@PathVariable String claimNumber) {
    return claims.triage(claimNumber);
  }
}
