package com.pthanureddy.claims.ui;

import com.pthanureddy.claims.application.ClaimUseCases;
import com.pthanureddy.claims.application.ClaimView;
import com.pthanureddy.claims.application.CreateClaimCommand;
import com.pthanureddy.claims.domain.LossType;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.BigDecimalField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.math.BigDecimal;

@Route("")
@PageTitle("Industrial Claims")
public class ClaimsView extends VerticalLayout {
  private final ClaimUseCases claims;
  private final Grid<ClaimView> grid = new Grid<>(ClaimView.class, false);
  private final TextField policyNumber = new TextField("Policy number");
  private final TextField insuredName = new TextField("Insured organisation");
  private final ComboBox<LossType> lossType = new ComboBox<>("Loss type");
  private final BigDecimalField reportedAmount = new BigDecimalField("Reported amount");
  private final TextField currency = new TextField("Currency");
  private final TextArea description = new TextArea("Loss description");
  private final Button submit = new Button("Register claim");

  public ClaimsView(ClaimUseCases claims) {
    this.claims = claims;
    setSizeFull();
    configureFields();
    configureGrid();
    submit.addClickListener(event -> createClaim());
    add(
        new H1("Industrial claims workflow"),
        new Paragraph(
            "Register a claim, inspect its workflow status, and run guarded automated triage."),
        new HorizontalLayout(policyNumber, insuredName, lossType, reportedAmount, currency),
        description,
        submit,
        grid);
    refresh();
  }

  private void configureFields() {
    policyNumber.setPlaceholder("POL-ABC123");
    insuredName.setPlaceholder("Example Manufacturing AB");
    lossType.setItems(LossType.values());
    currency.setValue("EUR");
    currency.setMaxLength(3);
    description.setWidthFull();
    description.setMinLength(10);
    submit.setId("register-claim");
  }

  private void configureGrid() {
    grid.addColumn(ClaimView::claimNumber).setHeader("Claim").setAutoWidth(true);
    grid.addColumn(ClaimView::insuredName).setHeader("Insured").setAutoWidth(true);
    grid.addColumn(ClaimView::lossType).setHeader("Loss type").setAutoWidth(true);
    grid.addColumn(ClaimView::reportedAmount).setHeader("Amount").setAutoWidth(true);
    grid.addColumn(ClaimView::currency).setHeader("Currency").setAutoWidth(true);
    grid.addColumn(ClaimView::status).setHeader("Status").setAutoWidth(true);
    grid.addColumn(ClaimView::riskScore).setHeader("Risk score").setAutoWidth(true);
    grid.setSizeFull();
  }

  private void createClaim() {
    if (policyNumber.isEmpty()
        || insuredName.isEmpty()
        || lossType.isEmpty()
        || reportedAmount.isEmpty()
        || description.isEmpty()) {
      Notification.show("Complete all required fields");
      return;
    }
    claims.create(
        new CreateClaimCommand(
            policyNumber.getValue(),
            insuredName.getValue(),
            lossType.getValue(),
            reportedAmount.getValue(),
            currency.getValue(),
            description.getValue()));
    clearForm();
    refresh();
    Notification.show("Claim registered");
  }

  private void refresh() {
    grid.setItems(claims.list());
  }

  private void clearForm() {
    policyNumber.clear();
    insuredName.clear();
    lossType.clear();
    reportedAmount.clear();
    description.clear();
  }

  Grid<ClaimView> grid() {
    return grid;
  }

  TextField policyNumber() {
    return policyNumber;
  }

  TextField insuredName() {
    return insuredName;
  }

  ComboBox<LossType> lossType() {
    return lossType;
  }

  BigDecimalField reportedAmount() {
    return reportedAmount;
  }

  TextArea description() {
    return description;
  }

  Button submit() {
    return submit;
  }

  static CreateClaimCommand exampleCommand() {
    return new CreateClaimCommand(
        "POL-ABC123",
        "Example Manufacturing AB",
        LossType.FIRE,
        new BigDecimal("50000"),
        "EUR",
        "Contained machinery fire with a completed incident report");
  }
}
