package com.pthanureddy.claims.process;

import com.pthanureddy.claims.application.ClaimView;
import io.camunda.client.CamundaClient;
import java.util.Map;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "claims.camunda.start-processes", havingValue = "true")
public class CamundaProcessGateway implements ProcessGateway {
  private final CamundaClient client;

  public CamundaProcessGateway(CamundaClient client) {
    this.client = client;
  }

  @Override
  public String start(ClaimView claim) {
    var event =
        client
            .newCreateInstanceCommand()
            .bpmnProcessId("industrial-claim")
            .latestVersion()
            .variables(
                Map.of(
                    "claimNumber", claim.claimNumber(),
                    "policyNumber", claim.policyNumber(),
                    "lossType", claim.lossType().name(),
                    "reportedAmount", claim.reportedAmount(),
                    "currency", claim.currency(),
                    "description", claim.description()))
            .send()
            .join();
    return Long.toString(event.getProcessInstanceKey());
  }
}
