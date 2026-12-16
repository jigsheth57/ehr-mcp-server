# ehr-mcp-server

MCP (Model Context Protocol) server that exposes patient Electronic Health Record data to AI agents. It is the data-access tool layer of the clinical triage system: agents never touch the database directly, they call these tools.

## Tools

| Tool | Purpose |
|---|---|
| `getPatientEhr(patientId)` | Returns a patient's allergies, active diagnoses and current medications from Postgres (patients `P101`–`P120`) |
| `checkContraindication(proposedDrug, existingEntity)` | Flags contraindications between a proposed drug and a documented allergy or active medication |

## Stack

Spring Boot 4.1.x, Spring AI 2.0.x MCP server (stateless streamable HTTP at `/mcp`), Spring Data JPA, PostgreSQL, Java 17.

## Architecture

This service is one component of the **Multi-Agent Clinical Triage System**. The full application and platform-stack diagrams live in the Clinical Triage UI repo:

- [`architecture.html`](https://github.com/jigsheth57/clinical-triage-ui/blob/main/public/architecture.html) — app/service diagram, Tanzu Platform on VCF stack, request flow (also served by the UI at `/architecture.html`)
- [`deployment-guide.html`](https://github.com/jigsheth57/clinical-triage-ui/blob/main/public/deployment-guide.html) — ordered, step-by-step deployment of all components (also served at `/deployment-guide.html`)

```
Browser ─SSO─> clinical-triage-sso-gateway ─> clinical-triage-ui ─> triage-orchestrator-agent
                (p-identity)                    (React + nginx)       │ A2A (JSON-RPC)
                                                                      v
                                                               pharmacist-agent ─MCP─> mcp-gateway ─> ehr-mcp-server ─> Postgres
                                                                      │
                                                               clinical-llm (ai-models, OpenAI-compatible)
```

The pharmacist reaches EHR tools only via the MCP Gateway (no direct network policy to ehr-mcp). All service-to-service traffic uses internal `*.apps.internal` routes (container-to-container), each hop allowed by an explicit `cf add-network-policy`. Only the SSO gateway has a public route.

**Role here:** tool server, called by `pharmacist-agent` **only through the MCP Gateway** (`clinical-mcp-gateway-1`, `<gateway>/ehr-mcp/mcp`). Internal route `ehr-mcp.apps.internal`; no direct network policy from the agent.

## Run locally

```bash
mvn spring-boot:run   # needs a local Postgres, see src/main/resources/application.yaml
```

## Deploy to Tanzu Platform (Cloud Foundry)

```bash
mvn clean package -DskipTests
cf push                                   # manifest.yaml; binds ehr-postgres-db, route ehr-mcp.apps.internal
```

Bind it to the `mcp-gateway` service (`cf bind-service ehr-mcp clinical-mcp-gateway-1`) so the gateway exposes it at `/ehr-mcp/mcp`.
