# FabBid PostgreSQL deployment

## Requirements
Java 17, Maven, Windows Jenkins agent `dev_environment`, Podman, and a reachable PostgreSQL database with an existing schema. EclipseLink remains the JPA provider. The four database-backed services must use the same database, schema and credentials. The database account must have appropriate access, including table/index/constraint creation and modification during bootstrap. Prefer a dedicated application schema and role. No embedded database or development secrets are supplied.

## Jenkins configuration
Use the Jenkinsfile (or identical Jenkins.txt) in each service directory. The checkout repository, branch, agent and backend names follow the supplied pipeline. All containers must share `fabbid-dev-network` on the same Podman machine. Configure these Jenkins credentials before deployment:

| Credential ID | Type | Runtime variables |
|---|---|---|
| fab-bid-git-credentials | Git username/password | checkout |
| COMMERCE_DB_URL | Secret text | DB_URL (jdbc:postgresql://<reachable-host>:<port>/<database>) |
| COMMERCE_DB_CREDENTIAL | Username with password | DB_USER, DB_PASSWORD |
| FABBID_JWT_SECRET | Secret text | JWT_SECRET |
| FABBID_INTERNAL_SECRET | Secret text | INTERNAL_SECRET |
| FABBID_ADMIN_EMAIL | Secret text | DEV_ADMIN_EMAIL |
| FABBID_ADMIN_PASSWORD | Secret text | DEV_ADMIN_PASSWORD |

JWT and internal secrets must be distinct and shared by all six clients; admin credentials seed only an absent administrator. Set DB_SCHEMA (default Jenkins parameter public) identically in the four jobs. Set FRONTEND_ORIGIN in Jenkins for gateway and auction to the actual browser origin (no trailing slash). CURRENCIES is configured in the procurement Jenkinsfile. No credentials should be committed to Git. Restrict access to container inspection and logs.

## Database bootstrap
Provision the database and schema first. For a new empty schema, optionally run `database/postgresql-schema.sql` with psql using the same schema search_path and ON_ERROR_STOP enabled. This script creates the 19 tables before cross-service constraints and is for a fresh schema only; review it before executing. Otherwise the services create their own tables and constraints in dependency order. Do not run on an existing partially populated schema without inspection. No legacy data migration is included; preserve/export existing data separately. Existing upload files are not migrated by the application. Persistent storage volumes are retained during redeployment.

## First deployment sequence
1. Discovery (8032:8761) creates the shared Podman network.
2. Gateway (8033:8080).
3. Identity (8034:8081).
4. Procurement (8035:8082).
5. Auction (8036:8085).
6. Order (8037:8084).
7. Admin (8038:8085).
8. Frontend (separate approved host port).

Each job packages and runs unit tests (`mvn clean verify`) before container removal; it then removes the old container and old dev/candidate tags, builds only the dev image, starts the new container with runtime variables, and checks health. No automatic rollback; image build failure after removal causes downtime. Review test reports before deploying. Windows host loopback is used only for deployment health probes, not for service communication.

## Running without Jenkins
Supply the values for the placeholders in each service's application.yml using your shell or IDE environment. All services need SERVER_PORT and SERVER_ADDRESS; clients also need EUREKA_URL and SERVICE_HOSTNAME, plus JWT_SECRET and INTERNAL_SECRET. The gateway URL (GATEWAY_URL) is an accessible gateway address from the process, PUBLIC_GATEWAY_URL is the browser-accessible gateway address for Swagger. For gateway and auction set FRONTEND_ORIGIN. Database services require DB_URL, DB_USER, DB_PASSWORD, DB_SCHEMA and STORAGE_DIR. Identity also requires DEV_ADMIN_EMAIL and DEV_ADMIN_PASSWORD; procurement also requires CURRENCIES (e.g. INR,USD,EUR,GBP). SERVICE_PREFER_IP defaults to false. Start services in the above dependency order. No built-in local URLs or passwords are supplied in runtime Java/YAML.

## Verification limitations
The 629 declared @Test methods in 55 classes are counted from source, not executed. Controller tests cover successful delegation, service exception propagation and malformed HTTP inputs where applicable; targeted unit tests cover selected business/security rules. They do not demonstrate end-to-end transaction, PostgreSQL, network or concurrency correctness. Java syntax parsing succeeded, but Maven, PostgreSQL and Podman were unavailable in the authoring environment. Run Jenkins builds and verify registration, document storage, RFQ, auction and payment workflows in a staging deployment before relying on the system.
