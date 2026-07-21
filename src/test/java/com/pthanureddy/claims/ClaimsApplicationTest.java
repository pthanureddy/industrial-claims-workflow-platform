package com.pthanureddy.claims;

import static org.assertj.core.api.Assertions.assertThat;

import com.pthanureddy.claims.application.ClaimUseCases;
import com.pthanureddy.claims.process.ProcessGateway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@ActiveProfiles("test")
class ClaimsApplicationTest {
  @Autowired private ClaimUseCases claims;
  @Autowired private ProcessGateway processGateway;

  @Test
  void startsWithOfflineProcessAdapter() {
    assertThat(claims).isNotNull();
    assertThat(processGateway.getClass().getSimpleName()).contains("AuditOnlyProcessGateway");
  }
}
