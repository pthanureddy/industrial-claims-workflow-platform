package com.pthanureddy.claims.ui;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.pthanureddy.claims.application.ClaimUseCases;
import com.pthanureddy.claims.application.CreateClaimCommand;
import com.pthanureddy.claims.domain.LossType;
import com.vaadin.flow.component.UI;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class ClaimsViewTest {
  private ClaimUseCases claims;
  private ClaimsView view;
  private UI ui;

  @BeforeEach
  void setUp() {
    ui = new UI();
    UI.setCurrent(ui);
    claims = mock(ClaimUseCases.class);
    when(claims.list()).thenReturn(List.of());
    view = new ClaimsView(claims);
    ui.add(view);
    UI.setCurrent(ui);
  }

  @AfterEach
  void tearDown() {
    UI.setCurrent(null);
  }

  @Test
  void loadsCurrentClaimsOnConstruction() {
    verify(claims).list();
    assertThat(view.grid()).isNotNull();
  }

  @Test
  void doesNotSubmitIncompleteClaim() {
    view.submit().click();
    verify(claims, never()).create(any());
  }

  @Test
  void submitsCompletedClaimAndClearsForm() {
    view.policyNumber().setValue("POL-ABC123");
    view.insuredName().setValue("Example Manufacturing AB");
    view.lossType().setValue(LossType.FIRE);
    view.reportedAmount().setValue(new BigDecimal("50000"));
    view.description().setValue("Contained machinery fire with a completed incident report");

    view.submit().click();

    var command = ArgumentCaptor.forClass(CreateClaimCommand.class);
    verify(claims).create(command.capture());
    assertThat(command.getValue()).isEqualTo(ClaimsView.exampleCommand());
    assertThat(view.policyNumber().isEmpty()).isTrue();
    assertThat(view.description().isEmpty()).isTrue();
  }
}
