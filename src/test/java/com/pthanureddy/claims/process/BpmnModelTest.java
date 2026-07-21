package com.pthanureddy.claims.process;

import static org.assertj.core.api.Assertions.assertThat;

import io.camunda.zeebe.model.bpmn.Bpmn;
import io.camunda.zeebe.model.bpmn.instance.ExclusiveGateway;
import io.camunda.zeebe.model.bpmn.instance.ServiceTask;
import io.camunda.zeebe.model.bpmn.instance.UserTask;
import io.camunda.zeebe.model.bpmn.instance.zeebe.ZeebeTaskDefinition;
import java.io.InputStream;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

class BpmnModelTest {
  @Test
  void modelIsExecutableAndValid() {
    var model = loadModel();
    Bpmn.validateModel(model);
    Object process = model.getModelElementById("industrial-claim");
    assertThat(process).isNotNull();
    assertThat(model.getModelElementsByType(ServiceTask.class)).hasSize(3);
    assertThat(model.getModelElementsByType(ExclusiveGateway.class)).hasSize(2);
    assertThat(model.getModelElementsByType(UserTask.class)).hasSize(1);
  }

  @Test
  void serviceTasksMatchWorkerTypes() {
    var model = loadModel();
    Set<String> types =
        model.getModelElementsByType(ServiceTask.class).stream()
            .map(task -> task.getSingleExtensionElement(ZeebeTaskDefinition.class).getType())
            .collect(Collectors.toSet());
    assertThat(types)
        .containsExactlyInAnyOrder("validate-policy", "ai-claim-triage", "record-decision");
  }

  private io.camunda.zeebe.model.bpmn.BpmnModelInstance loadModel() {
    InputStream input = getClass().getResourceAsStream("/processes/industrial-claim.bpmn");
    assertThat(input).isNotNull();
    return Bpmn.readModelFromStream(input);
  }
}
