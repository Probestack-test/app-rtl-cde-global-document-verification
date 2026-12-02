# Cloud Run Deployment

This generated service includes GitHub Actions CI/CD for Google Cloud Run.

## Generated Values

| Setting | Value |
| --- | --- |
| GCP project | `probestack-prod` |
| Region | `us-central1` |
| Service name | `global-document-verification` |
| Service account | `github-actions-forgecrux@probestack-prod.iam.gserviceaccount.com` |
| Workload identity provider | `projects/861433193200/locations/global/workloadIdentityPools/github-pool/providers/github-provider` |
| Artifact Registry host | `us-central1-docker.pkg.dev` |
| Artifact Registry repository | `probestack-prod/probestack-prod-apps` |

## Required GCP Setup

Before the workflow can deploy, confirm these resources exist:

1. A Google Cloud project with Cloud Run, Artifact Registry, IAM Credentials, and Cloud Build APIs enabled.
2. An Artifact Registry Docker repository matching the generated workflow values.
3. A deployer service account with permissions to push images and deploy Cloud Run services.
4. A Workload Identity Federation provider that trusts this GitHub repository.

## Local Docker Build

```bash
docker build -t global-document-verification:local .
docker run --rm -p 8080:8080 global-document-verification:local
```

## Manual Cloud Run Deploy

```bash
IMAGE=us-central1-docker.pkg.dev/probestack-prod/probestack-prod-apps/global-document-verification:manual

docker build -t ${IMAGE} .
docker push ${IMAGE}

gcloud run deploy global-document-verification \
  --image=${IMAGE} \
  --platform=managed \
  --region=us-central1 \
  --allow-unauthenticated \
  --port=8080
```

## GitHub Actions

The workflow at `.github/workflows/ci-cd.yml` runs on every push and deploys the latest commit to Cloud Run. Pull requests run build and test only.

## Secrets and demo defaults

For the demo the service runs with nothing set: `application.properties` carries fallback values for the Equifax sandbox
client, the secret of the service client and the MongoDB connection of the audit trail. An environment variable of the same
name always wins, so a real deployment overrides them from Google Secret Manager:

| Environment variable | What it holds |
|---|---|
| `EQUIFAX_CLIENT_ID`, `EQUIFAX_CLIENT_SECRET` | Client of the Equifax application |
| `APP_SECURITY_OAUTH2_CLIENT_SECRET` | Secret of the client that gets tokens from this service |
| `MONGODB_URI` | Connection string of the MongoDB that keeps the audit trail |

To use Secret Manager add `--set-secrets="EQUIFAX_CLIENT_ID=<secret>:latest,..."` to the `gcloud run deploy` step of the workflow
and remove the fallbacks from `application.properties` before production. The fallbacks are in the repository, so they are in its
history too: rotate them after the demo.

Without a reachable database the service keeps answering; only the audit records are dropped, with a warning in the log.

The audit trail is the collection `global_document_verification_audit_log` of the database `global_document_verification`
(change it with `MONGODB_DATABASE`).

The build runs `mvn test` and an OWASP Dependency-Check scan that fails on any HIGH vulnerability. Add the secret
`NVD_API_KEY` to the GitHub repository for the scan.
