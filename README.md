 # Exchange Rates Microservice

 ## Overview
 A Spring Boot (Kotlin) service that fetches FX rates from an external provider, stores
 the latest snapshot plus history, rotates API keys, and exposes internal APIs plus a
 healthcheck dashboard.

 ## Quick Start
 1. Set required values in `.env` (or environment).
 2. Run the app:
    ```
    ./gradlew bootRun
    ```
 3. Verify health:
    - `GET /healthcheck` (public)
    - `GET /healthcheck/dashboard` (public HTML)

 ## Security
 Internal JSON APIs under `/internal/**` require:
 - Header: `X-Internal-Token: <INTERNAL_TOKEN>`

 ## History Retention
 - History is kept for `exchange.history.retention-days` (default 7).
 - Cleanup runs daily at 03:00 server time.

 ## Tech Stack
 - Kotlin, Spring Boot, Spring Data JPA
 - PostgreSQL
 - WebClient for external provider
