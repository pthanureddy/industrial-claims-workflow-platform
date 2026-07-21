package com.pthanureddy.claims.process;

import com.pthanureddy.claims.application.ClaimView;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(
    name = "claims.camunda.start-processes",
    havingValue = "false",
    matchIfMissing = true)
public class AuditOnlyProcessGateway implements ProcessGateway {
  private static final Logger LOG = LoggerFactory.getLogger(AuditOnlyProcessGateway.class);

  @Override
  public String start(ClaimView claim) {
    String reference = "offline:" + claim.claimNumber();
    LOG.info("Camunda start disabled; retained workflow reference {}", reference);
    return reference;
  }
}
