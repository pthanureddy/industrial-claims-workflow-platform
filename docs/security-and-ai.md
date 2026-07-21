# Security and AI design notes

## Security controls

- Azure Bicep defaults the Container App to internal ingress.
- A user-assigned managed identity reads the database credential through a Key Vault secret reference; the secret is not placed in source control.
- Key Vault uses RBAC, soft delete, and purge protection.
- PostgreSQL connections require TLS in the application connection string.
- The REST endpoint validates required fields, currency length, description length, and positive amounts.
- JPA optimistic locking prevents silent last-write-wins updates to the claim aggregate.
- Actuator exposure is limited to health, info, and metrics.

The sample does not implement end-user authentication, policy authorization, private endpoints, database Entra authentication, or a web application firewall. Those are mandatory design items before a production deployment. The included Azure firewall rule permits Azure-hosted services for a demonstrable reference deployment and should be replaced by private networking.

## Agentic-AI boundary

The `ClaimTriageAgent` follows an observable tool-use loop: inspect claim context, call a policy lookup tool, call a risk-signal tool, decide a route, and return a trace with reasons. It is intentionally deterministic and does **not** call an LLM. This makes the decisions reproducible in tests and prevents unsupported autonomous claim decisions.

All policy exceptions, incomplete evidence, large losses, and high-risk indicators require human review. The automated fast-track result is a routing recommendation, not a coverage or payment decision. A production LLM integration would additionally need model evaluation, prompt/version provenance, PII controls, human-override capture, drift monitoring, and an incident rollback path.
