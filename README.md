# edge-service

Harvest Share API gateway: OIDC login (Keycloak), Redis sessions and per-user rate limiting, token relay.

Routes (prefix is stripped): `/donation/**` -> :9001, `/matching/**` -> :9002, `/route/**` -> :9003.
Everything except `/actuator/health/**` requires login. CSRF protection stays enabled.

## Run

Needs the platform from `harvest-share-deployment` (`docker compose up -d`) and `127.0.0.1 keycloak` in your hosts file.

    ./gradlew bootRun

Override service URLs with `DONATION_SERVICE_URL`, `MATCHING_SERVICE_URL`, `ROUTE_SERVICE_URL`.
The client secret defaults to the development value in the realm file; override with `EDGE_CLIENT_SECRET`.

## Test

    ./gradlew build     # needs Docker (Testcontainers starts Redis)
