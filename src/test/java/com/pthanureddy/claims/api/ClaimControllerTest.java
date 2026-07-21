package com.pthanureddy.claims.api;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pthanureddy.claims.application.ClaimNotFoundException;
import com.pthanureddy.claims.application.ClaimUseCases;
import com.pthanureddy.claims.application.ClaimView;
import com.pthanureddy.claims.application.DuplicateClaimException;
import com.pthanureddy.claims.domain.ClaimStatus;
import com.pthanureddy.claims.domain.LossType;
import com.pthanureddy.claims.domain.TriageAssessment;
import com.pthanureddy.claims.domain.TriageRoute;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class ClaimControllerTest {
  private ClaimUseCases claims;
  private MockMvc mvc;
  private ObjectMapper mapper;

  @BeforeEach
  void setUp() {
    claims = mock(ClaimUseCases.class);
    mapper = new ObjectMapper().findAndRegisterModules();
    mvc =
        MockMvcBuilders.standaloneSetup(new ClaimController(claims))
            .setControllerAdvice(new ApiExceptionHandler())
            .setMessageConverters(new MappingJackson2HttpMessageConverter(mapper))
            .build();
  }

  @Test
  void createsClaim() throws Exception {
    when(claims.create(any())).thenReturn(view("CLM-1"));
    mvc.perform(
            post("/api/v1/claims")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(validRequest())))
        .andExpect(status().isCreated())
        .andExpect(header().string("Location", "/api/v1/claims/CLM-1"))
        .andExpect(jsonPath("$.claimNumber").value("CLM-1"));
  }

  @Test
  void rejectsInvalidClaimWithStructuredProblem() throws Exception {
    var invalid = new CreateClaimRequest("", "", null, BigDecimal.ZERO, "EU", "short");
    mvc.perform(
            post("/api/v1/claims")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(invalid)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.title").value("Invalid claim request"))
        .andExpect(
            jsonPath("$.detail").value(org.hamcrest.Matchers.containsString("policyNumber")));
  }

  @Test
  void listsAndGetsClaims() throws Exception {
    when(claims.list()).thenReturn(List.of(view("CLM-2"), view("CLM-1")));
    when(claims.get("CLM-1")).thenReturn(view("CLM-1"));
    mvc.perform(get("/api/v1/claims"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].claimNumber").value("CLM-2"));
    mvc.perform(get("/api/v1/claims/CLM-1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.claimNumber").value("CLM-1"));
  }

  @Test
  void triagesClaim() throws Exception {
    when(claims.triage("CLM-1"))
        .thenReturn(
            new TriageAssessment(TriageRoute.EXPERT_REVIEW, 80, true, List.of("large"), List.of()));
    mvc.perform(post("/api/v1/claims/CLM-1/triage"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.route").value("EXPERT_REVIEW"))
        .andExpect(jsonPath("$.riskScore").value(80));
  }

  @Test
  void mapsNotFoundAndDuplicateProblems() throws Exception {
    when(claims.get("missing")).thenThrow(new ClaimNotFoundException("missing"));
    mvc.perform(get("/api/v1/claims/missing"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.title").value("Claim not found"));

    when(claims.create(any())).thenThrow(new DuplicateClaimException("CLM-1"));
    mvc.perform(
            post("/api/v1/claims")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(validRequest())))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.title").value("Duplicate claim"));
  }

  private CreateClaimRequest validRequest() {
    return new CreateClaimRequest(
        "POL-ABC123",
        "Example Industries",
        LossType.FIRE,
        new BigDecimal("125000"),
        "EUR",
        "A documented industrial fire loss");
  }

  private ClaimView view(String number) {
    Instant now = Instant.parse("2026-07-21T10:00:00Z");
    return new ClaimView(
        UUID.randomUUID(),
        number,
        "POL-ABC123",
        "Example Industries",
        LossType.FIRE,
        new BigDecimal("125000"),
        "EUR",
        "A documented industrial fire loss",
        ClaimStatus.TRIAGE_PENDING,
        null,
        null,
        now,
        now);
  }
}
