# Governance compliance

How this service meets each rule of the microservice governance policy, and where to see it. Rules marked
"not applicable" or "exception" say why.

## Security

| Rule | Status | How |
|---|---|---|
| CR_MICROSERVICE_SEC_001 TLS 1.2+ | Met | `server.ssl.enabled-protocols=TLSv1.2,TLSv1.3` (`application.properties`). On Cloud Run TLS ends at the platform, which refuses anything below 1.2. |
| CR_MICROSERVICE_SEC_002 Secrets via vault, never code | **Not met while the demo fallbacks exist** | By request, `application.properties` carries fallback values (`${ENV_VAR:value}`) for the Equifax sandbox client, the secret of the service client and the Atlas connection, so the demo runs with nothing set. A static scan will report them. Environment variables and Secret Manager override them. Remove the fallbacks (leave `${ENV_VAR:}`) before production and rotate the values; the rest of the repository has no secret, and tests use random values made at run time. |
| CR_MICROSERVICE_SEC_003 Authentication required | Met | Every path except the public list in `SecurityConfig.PUBLIC_ENDPOINTS` (health, info, Prometheus, OpenAPI and Swagger documents) needs a valid access token. Reading metrics and log levels needs a token too. `ProxyEndToEndTest` covers it. |
| CR_MICROSERVICE_SEC_004 Authorization scopes declared | Met | `api.read` for `/status` and `/image-requests`, `api.write` for the rest, declared per operation in the OpenAPI document (`security` with an `oauth2` client credentials scheme) and enforced in `SecurityConfig`. `ScopeEnforcementTest`. |
| CR_MICROSERVICE_SEC_005 Input validation | Met | The controllers validate every request body against the generated schema constraints (`@Valid`, plus `GeneratedRequestValidator`, on by default) before the service runs. A violation is a 400 with `validation_error`. There are no query parameters. |
| CR_MICROSERVICE_SEC_006 Rate limiting policy | Met | 120 calls per minute per consumer (`app.rate-limit.requests-per-minute`), declared in the OpenAPI document (`x-rate-limit`, a 429 response with `Retry-After`, `X-RateLimit-Limit`, `X-RateLimit-Remaining`). `RateLimitFilterTest`, `RateLimitEndToEndTest`. |
| CR_MICROSERVICE_SEC_007 CORS allow-list | Met | `CorsConfig` allows no origin until `CORS_ALLOWED_ORIGINS` lists them; never `*`; credentials only with an explicit list. |
| CR_MICROSERVICE_SEC_008 Dependency scan | Not met (recommended rule) | The OWASP Dependency-Check step was taken out of the pipeline: without an NVD API key it downloads 430,000 records and takes far too long. To bring it back, add a repository secret `NVD_API_KEY` and a step `mvn org.owasp:dependency-check-maven:check -DfailBuildOnCVSS=7 -DnvdApiKey=${{ secrets.NVD_API_KEY }}`, or run it on a schedule instead of on every push. |

## Documentation

| Rule | Status | How |
|---|---|---|
| CR_MICROSERVICE_DOC_001 OpenAPI present | Met | `src/main/resources/openapi.yaml` (copy in `docs/api-spec/`), served at `/openapi/global-document-verification.yaml`; version `3.1.0` in `info.version`. |
| CR_MICROSERVICE_DOC_002 Summaries and descriptions | Met | Every operation has a `summary` and a `description`. |
| CR_MICROSERVICE_DOC_004 Error schemas | Met | Every 4xx and 5xx response names a schema (`ErrorResponse` of Equifax, `ServiceError` for answers of this service). |
| CR_MICROSERVICE_DOC_003 Response examples | Met | Every 2xx response has examples. The images in the sample requests are shortened to a note. |
| CR_MICROSERVICE_DOC_005 Deprecation flags | Not applicable | No operation is deprecated. |

## Logging

| Rule | Status | How |
|---|---|---|
| CR_MICROSERVICE_LOG_001 Structured logging | Met | JSON lines with correlation ids (`logback-spring.xml`, `HttpLoggingFilter`). |
| CR_MICROSERVICE_LOG_002 No personal data in logs | Met | Request and response bodies are not logged. `SensitiveDataMasker` masks credentials and personal fields (phone, email, ssn, consumer id, document and selfie images) in headers, query strings and JSON. The audit trail keeps only a hash of the consumer. `SensitiveDataMaskerTest`, `ProxyEndToEndTest`. |
| CR_MICROSERVICE_LOG_003 Audit log on write paths | Met | Every call (all five operations are POST) writes one record to the collection `global_document_verification_audit_log`: who (client of the token), when, what (operation, reference, outcome, provider status and transaction id), how long. Written in the background; never delays or fails a call. |
| CR_MICROSERVICE_LOG_004 Correlation id propagation | Met | `X-Correlation-ID` (or a generated one) is in every log line and in the response, and goes to Equifax as `X-Correlation-Id`; the caller's `efx-client-correlationId` goes to Equifax and into the audit record. |
| CR_MICROSERVICE_LOG_005 Log level at runtime | Met | `POST /actuator/loggers/{name}` with a token that holds `api.write`. |

## Performance

| Rule | Status | How |
|---|---|---|
| CR_MICROSERVICE_PERF_004 Idempotency keys | Met | `Idempotency-Key` on `/initiate`, `/initiate-token`, `/image-verification`: a repeat with the same key and body is answered from the first answer (`Idempotent-Replayed: true`) and is not sent to Equifax again; the same key with another body is a 422. `IdempotencyStoreTest`, `ProxyEndToEndTest`. |
| CR_MICROSERVICE_PERF_001 Timeouts | Met | Connect 5 s, read 10 s towards Equifax; 3 s towards the database. |
| CR_MICROSERVICE_PERF_002 Pagination | Not applicable | No operation returns a collection. |
| CR_MICROSERVICE_PERF_003 Compression | Met | `server.compression.enabled=true`. |
| CR_MICROSERVICE_PERF_005 Cache-Control | Met | GET responses carry `Cache-Control: no-store` (`CacheControlConfig`). |

## Health

| Rule | Status | How |
|---|---|---|
| CR_MICROSERVICE_HEALTH_001 Probes | Met | `/actuator/health`, `/liveness`, `/readiness`; the database is not part of readiness, so an audit database that is away never takes the service out of rotation. |
| CR_MICROSERVICE_HEALTH_004 Graceful shutdown | Met | `server.shutdown=graceful`; queued audit records are written before the service stops. |
| CR_MICROSERVICE_HEALTH_002 Metrics | Met | `/actuator/prometheus`. |
| CR_MICROSERVICE_HEALTH_003 Tracing | Met | Micrometer tracing with the Brave bridge; W3C trace headers are propagated by the instrumented HTTP client. |

## General

| Rule | Status | How |
|---|---|---|
| CR_MICROSERVICE_GEN_003 LICENSE and ownership | Met | `LICENSE`, `OWNERS`, `.github/CODEOWNERS`. Replace the squad and contact in `OWNERS` and `CODEOWNERS` with the real ones. |
| CR_MICROSERVICE_GEN_001 Semantic versioning | Met | Service `1.0.0` (pom), API `3.1.0`. |
| CR_MICROSERVICE_GEN_00x Consistent naming | Exception | The paths (`/initiate`, `/image-requests` ...) are Equifax's and are kept so a client only changes the host. JSON fields are camelCase. |

## Code analysis rules

No `printStackTrace`, no empty catch block, no unused import, no line over 500 characters, no method over 50 lines in the
code written for this service, every public method has Javadoc, resources are closed with try-with-resources, and no
literal credential is assigned anywhere.
