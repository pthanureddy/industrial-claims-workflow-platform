# Industrial Claims Workflow Platform

[![CI](https://github.com/pthanureddy/industrial-claims-workflow-platform/actions/workflows/ci.yml/badge.svg)](https://github.com/pthanureddy/industrial-claims-workflow-platform/actions/workflows/ci.yml)

A production-minded reference application for registering and routing synthetic industrial-insurance claims. It combines Java 17, Spring Boot, a server-side Vaadin UI, a Camunda 8 BPMN process, a guarded tool-using triage agent, PostgreSQL, Docker, and Azure Bicep.

> Portfolio scope: this repository uses synthetic data and rules. It has not processed insurer or customer data and has not been deployed to a live insurer, Camunda, or Azure production environment.

## What it demonstrates

- One application layer shared by a Vaadin operations UI and versioned REST endpoints.
- An executable Camunda 8 BPMN model with policy validation, automated triage, gateways, expert review, and decision recording.
- Typed Camunda job workers for `validate-policy`, `ai-claim-triage`, and `record-decision`.
- A deterministic agentic pattern that invokes typed policy and risk tools, produces a trace, and sends material cases to a human.
- Spring Data JPA with optimistic locking and H2/PostgreSQL profiles.
- Azure Infrastructure as Code for Container Apps, PostgreSQL Flexible Server, managed identity, Key Vault, Log Analytics, and Application Insights.
- JUnit 5, Mockito, MockMvc, JPA slice, Spring context, BPMN-model, Vaadin component, and ArchUnit tests.
- Automated formatting and an 80% JaCoCo line-coverage gate in GitHub Actions.

## Request flow

```mermaid
sequenceDiagram
  actor Operator
  participant UI as Vaadin / REST
  participant App as Claim application service
  participant DB as JPA database
  participant Camunda as Camunda 8
  participant Agent as Triage agent
  Operator->>UI: Register synthetic claim
  UI->>App: CreateClaimCommand
  App->>DB: Persist TRIAGE_PENDING
  App->>Camunda: Start industrial-claim process
  Camunda->>Agent: Policy lookup + risk scan
  Agent-->>Camunda: Route, score, reasons, tool trace
  Camunda->>Camunda: Human-review gateway
  Camunda->>DB: Apply routing assessment
```

Camunda is disabled by default, so the application starts without external credentials and records an audit-only process reference. See [architecture](docs/architecture.md), [security and AI boundaries](docs/security-and-ai.md), and the [operations runbook](docs/operations.md).

## Run locally

Requirements: Java 17. Docker is optional.

```bash
./mvnw spring-boot:run
```

Open `http://localhost:8080`. H2 is used in memory. To run the packaged stack with PostgreSQL:

```bash
docker compose up --build
```

The committed Compose password is explicitly local-only. Do not reuse it outside a developer workstation.

## REST example

```bash
curl -i http://localhost:8080/api/v1/claims \
  -H 'Content-Type: application/json' \
  -d '{
    "policyNumber": "POL-ABC123",
    "insuredName": "Example Manufacturing AB",
    "lossType": "FIRE",
    "reportedAmount": 125000,
    "currency": "EUR",
    "description": "Contained machinery fire with a completed incident report"
  }'
```

Run deterministic triage for the returned claim number:

```bash
curl -X POST http://localhost:8080/api/v1/claims/CLM-20260721-0001/triage
```

Routes are `FAST_TRACK`, `EXPERT_REVIEW`, `DOCUMENTS_REQUIRED`, and `POLICY_EXCEPTION`. A route is workflow advice only—not an insurance coverage or payment decision.

## Quality gates

```bash
./mvnw --batch-mode verify
./mvnw --batch-mode -Pproduction package
az bicep build --file infra/main.bicep
docker build -t industrial-claims-workflow-platform:local .
```

`verify` runs tests, ArchUnit boundaries, Google Java Format through Spotless, and the JaCoCo gate. CI separately compiles the Bicep template and builds the production Vaadin container.

## Azure reference deployment

The Bicep template defaults to internal Container Apps ingress. Use a secure parameter source for the PostgreSQL administrator password:

```bash
az deployment group create \
  --resource-group <resource-group> \
  --template-file infra/main.bicep \
  --parameters environment=dev \
               postgresAdministratorPassword='<secure-value>'
```

The sample permits Azure-hosted services through a PostgreSQL firewall rule to keep the template compact. Replace this with private endpoints/VNet integration, database Entra authentication, user authentication/authorization, and a controlled ingress layer before any production use.

## Repository map

```text
src/main/java/.../domain       Claim aggregate and routing result
src/main/java/.../application  Transactional use cases
src/main/java/.../agent        Tool-using deterministic triage
src/main/java/.../process      Camunda workers and process gateways
src/main/java/.../api          Validated REST adapter
src/main/java/.../ui           Vaadin operations view
src/main/resources/processes   Executable BPMN model
infra                          Azure Bicep
docs                           Architecture, security, AI, and operations notes
```

## License

MIT
