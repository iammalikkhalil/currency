# Exchange Rates Service – Roadmap

This roadmap outlines the **phased development plan** for building, stabilizing, and scaling the Exchange Rates microservice.

The goal is to move from a **working local service** to a **production‑ready, observable, and extensible system** without over‑engineering.

---

## Phase 0 – Planning & Foundations

**Objective:** Lock requirements and avoid redesign later.

- Finalize system responsibilities (rates only)
- Confirm external provider (Open Exchange Rates)
- Define rate fetch frequency and jitter strategy
- Confirm two‑table storage model (latest + history)
- Define API usage tracking requirements
- Define smart key rotation goals
- Decide healthcheck visibility scope

**Exit Criteria:**
- Architecture is frozen
- Data model agreed
- No open design questions

---

## Phase 1 – Project Setup & Core Skeleton

**Objective:** Get a running Spring Boot service.

- Initialize Spring Boot (Kotlin) project
- Configure profiles (local / future prod)
- Setup PostgreSQL connection (local)
- Add basic project structure (packages, modules)
- Add basic health endpoint (service UP)

**Exit Criteria:**
- Service starts successfully
- DB connectivity verified
- Health endpoint reachable

---

## Phase 2 – Database & Persistence Layer

**Objective:** Establish correct data storage.

- Create `latest_exchange_rates` table
- Create `exchange_rates_history` table
- Create `api_keys` table
- Create `api_usage_stats` table
- Implement JPA entities and repositories
- Ensure history table is append‑only

**Exit Criteria:**
- Tables created
- Manual inserts/read tests successful
- Clear separation between latest & history

---

## Phase 3 – External API Integration

**Objective:** Fetch and validate exchange rates.

- Integrate external FX provider API
- Implement response validation
- Normalize snapshot data
- Handle provider errors gracefully
- Implement retry strategy (safe limits)

**Exit Criteria:**
- Rates can be fetched manually
- Invalid responses rejected
- No partial writes

---

## Phase 4 – Scheduler with Jitter

**Objective:** Automate rate fetching naturally.

- Implement hourly scheduler
- Add randomized jitter window
- Prevent overlapping executions
- Add manual trigger (internal use)

**Exit Criteria:**
- Rates fetched automatically
- Fetch time varies naturally
- Only one fetch runs at a time

---

## Phase 5 – Latest + History Write Flow

**Objective:** Make storage reliable and atomic.

- Insert snapshot into history table
- Upsert records into latest table
- Use transactions per fetch cycle
- Ensure failure leaves latest untouched

**Exit Criteria:**
- Latest always consistent
- History fully traceable
- Recovery from failure possible

---

## Phase 6 – API Usage Tracking

**Objective:** Gain visibility into provider usage.

- Track each external API request
- Attribute usage to API keys
- Maintain daily/monthly counters
- Persist usage safely

**Exit Criteria:**
- Accurate usage counts
- Data usable for automation
- Visible via internal inspection

---

## Phase 7 – Smart API Key Rotation

**Objective:** Automate quota safety.

- Implement key pool management
- Add usage‑aware selection
- Add soft & hard thresholds
- Add randomness to selection
- Exclude unhealthy keys

**Exit Criteria:**
- No single key dominates usage
- Rotation is automatic
- Quotas never breached

---

## Phase 8 – Degraded Mode & Edge Cases

**Objective:** Handle failure safely.

- Detect all‑keys‑exhausted state
- Stop external API calls
- Serve last known rates
- Mark data as stale
- Auto‑recover after quota reset

**Exit Criteria:**
- System never crashes
- No silent failures
- Predictable degraded behavior

---

## Phase 9 – Internal APIs for Consumers

**Objective:** Allow safe consumption.

- Expose read‑only internal APIs
- Get latest rate(s)
- Get historical rates
- Validate access boundaries

**Exit Criteria:**
- Consumers do not touch DB
- APIs stable and versionable

---

## Phase 10 – Healthcheck Dashboard

**Objective:** Improve operability.

- Extend healthcheck endpoint
- Show service status & uptime
- Show last fetch time
- Show data freshness
- Show API usage summary
- Show active key & provider status

**Exit Criteria:**
- One‑page operational visibility
- Useful during incidents

---

## Phase 11 – Hardening & Production Readiness

**Objective:** Make the service production‑safe.

- Add logging & metrics
- Add alerts for failures & staleness
- Secure health endpoints
- Validate configuration safety
- Load & soak testing (light)

**Exit Criteria:**
- No obvious failure paths
- Safe to deploy

---

## Phase 12 – Optional Enhancements (Future)

**Objective:** Extend without redesign.

- Add Redis caching
- Support multiple FX providers
- Provider failover strategy
- Event‑based propagation
- Cloud database migration

**Exit Criteria:**
- Backward compatible changes
- No core refactor required

---

## Roadmap Philosophy

- Build **correctly first**, then optimize
- Prefer clarity over cleverness
- Automate safety
- Observe everything
- Avoid premature complexity

---

## Final Note

This roadmap is intentionally **incremental**.
Each phase delivers value and reduces risk.

By following it, the Exchange Rates service will evolve from a simple local service into a **robust, production‑ready financial component**.
