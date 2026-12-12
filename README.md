# edge-service

API gateway: OIDC login (Keycloak), Redis sessions and per-user rate limiting, and token.

Routes : 
- `/donation/**` -> :9001, 
- `/matching/**` -> :9002, 
- `/route/**` -> :9003.

Everything except `/actuator/health/**` must login. We included CSRF protection.

## Run

It needs platform `harvest-share-deployment`, `docker compose up -d`, and `127.0.0.1 keycloak` in the hosts file.

`./gradlew bootRun`

Override service URLs with donation service URL, matching service URL, Route service URL.
The client secret defaults to the development value in the realm file; override with `EDGE_CLIENT_SECRET`.

## Test

- `./gradlew build `    
However, it needs Docker started.
