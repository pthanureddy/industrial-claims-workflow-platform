# Architecture

The platform uses a ports-and-adapters boundary around the claim use cases. The REST API and Vaadin UI call the same application service. JPA persists claim state, while a process gateway either records an offline workflow reference or starts the Camunda 8 BPMN process.

```mermaid
flowchart LR
  UI[Vaadin operations UI] --> UC[Claim use cases]
  API[Spring REST API] --> UC
  UC --> DB[(PostgreSQL / H2)]
  UC --> PG[Process gateway]
  PG --> BPMN[Camunda 8 process]
  BPMN --> W[Typed job workers]
  W --> AG[Deterministic triage agent]
  AG --> P[Policy lookup tool]
  AG --> R[Risk-signal tool]
  W --> UC
```

## Deliberate boundaries

- `domain` contains the claim aggregate, statuses, routes, and assessment result.
- `application` owns orchestration and transactions.
- `agent` contains the tool-using triage policy and its typed tools.
- `process` contains Camunda workers and process adapters.
- `api` and `ui` are delivery adapters.
- `infra` is independently compiled Bicep for Azure Container Apps, PostgreSQL, Key Vault, managed identity, Log Analytics, and Application Insights.

ArchUnit tests prevent the domain from depending on adapters and prevent the application layer from depending on the REST or UI packages.
