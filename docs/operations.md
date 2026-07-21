# Operations runbook

## Local modes

- Fast development: `./mvnw spring-boot:run` uses in-memory H2 and the audit-only process adapter.
- Container integration: `docker compose up --build` uses PostgreSQL.
- Camunda-connected mode: provide Camunda client credentials, set `CAMUNDA_CLIENT_ENABLED=true`, `CAMUNDA_DEPLOYMENT_ENABLED=true`, and `CLAIMS_CAMUNDA_START_PROCESSES=true`.

## Health and diagnostics

- Liveness: `/actuator/health/liveness`
- Readiness: `/actuator/health/readiness`
- Metrics inventory: `/actuator/metrics`
- Azure Container Apps console logs are routed to Log Analytics by Bicep.
- Application Insights is provisioned and its connection string is supplied to the container. Java auto-instrumentation is not bundled in this reference build.

## Release checks

1. Run `./mvnw --batch-mode verify`.
2. Build the production Vaadin artifact with `./mvnw --batch-mode -Pproduction package`.
3. Compile Bicep with `az bicep build --file infra/main.bicep`.
4. Build and scan the container image.
5. Deploy to a non-production resource group and verify health probes, logs, Key Vault access, migrations, and rollback.

## Known constraints

- Claim numbers use an in-process sequence and are suitable for the demonstrator only; production should use a database sequence or dedicated identifier service.
- Hibernate schema update is convenient locally; production should use versioned Flyway or Liquibase migrations.
- The policy lookup and risk-signal tools operate on synthetic rules, not insurer systems or customer data.
- No live Azure or Camunda environment is included or claimed.
