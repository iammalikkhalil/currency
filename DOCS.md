# Exchange Rates Microservice

## Overview

This service is a **dedicated Exchange Rates microservice** responsible for:
- Fetching currency exchange rates from an external provider (e.g. Open Exchange Rates)
- Storing **latest rates** for fast access
- Maintaining a **full historical audit trail** of rates
- Tracking **external API usage** and managing **multiple API keys**
- Automatically rotating API keys using a smart, usage-aware algorithm
- Exposing internal APIs and a lightweight **healthcheck dashboard**

The service is designed to be:
- Reliable
- Auditable
- Cost-safe
- Automation-friendly
- Easy to operate in production

---

## Goals & Non-Goals

### Goals
- Centralize exchange rate management
- Avoid runtime dependency on third-party APIs for consumers
- Respect provider rate limits
- Provide transparency and observability
- Support future scaling and provider changes

### Non-Goals
- Real-time trading or tick-level FX data
- Bid/ask spread or settlement pricing
- Public-facing APIs

---

## High-Level Architecture

```
External FX Provider
        ↓
Exchange Rates Microservice
        ↓
     PostgreSQL DB
```

Internal consumers interact **only with this service**, never with the external provider directly.

---

## Tech Stack

- **Language**: Kotlin
- **Framework**: Spring Boot
- **Database**: PostgreSQL (local initially)
- **Persistence**: Spring Data JPA
- **Scheduling**: Spring Scheduler

---

## Core Concepts

### 1. Snapshot-Based Rates

Rates are fetched as **snapshots**:
- One fetch = one snapshot
- All currencies share the same fetch timestamp
- Timestamp represents *fetch time*, not exact market time

This avoids false precision and aligns with provider guarantees.

---

## Database Design

### 1️⃣ latest_exchange_rates

**Purpose:** Fast access to the most recent rates.

Characteristics:
- One row per currency pair
- Overwritten on each successful fetch
- Represents current state

Example fields:
- base_currency
- target_currency
- rate
- fetched_at

---

### 2️⃣ exchange_rates_history

**Purpose:** Immutable audit log of all rate snapshots.

Characteristics:
- Append-only
- One row per currency per fetch
- Used for audits, analytics, and debugging

Example fields:
- base_currency
- target_currency
- rate
- fetched_at
- snapshot_id (optional)

---

### 3️⃣ api_keys

**Purpose:** Manage multiple external API keys.

Stores:
- Provider name
- API key (encrypted / secured)
- Monthly quota
- Status (active / disabled)

---

### 4️⃣ api_usage_stats

**Purpose:** Track API usage per key.

Stores:
- api_key_id
- request_count
- time_window (day / month)
- last_used_at

This table feeds the rotation algorithm and healthcheck.

---

## Rate Fetching Flow

```
Scheduler triggers
      ↓
Select API key
      ↓
Call external API
      ↓
Track API usage
      ↓
Validate response
      ↓
Insert history
      ↓
Update latest
```

If the fetch fails:
- Latest rates remain unchanged
- History is not polluted
- Failure is recorded

---

## Scheduling Strategy

- Fetch runs **approximately hourly**
- No fixed minute (uses jitter)
- Example: any time between minute 5–15 of the hour

This:
- Avoids robotic patterns
- Reduces provider-side detection risks
- Prevents thundering-herd problems

---

## API Key Rotation Strategy

### Design Principles
- Fully automated
- Usage-aware
- Evenly distributes traffic
- Never pushes a key near hard limits

### Conceptual Heuristic
1. Maintain a pool of active keys
2. Exclude unhealthy or near-limit keys
3. Prefer least-used keys
4. Apply light randomness to selection
5. Enforce soft and hard thresholds

This ensures:
- No single key handles all traffic
- Natural usage patterns
- Long-term quota safety

---

## Handling Key Exhaustion (Edge Case)

When **all keys are exhausted or disabled**:

System behavior:
- Stop external API calls
- Enter degraded mode
- Continue serving last known rates
- Clearly mark data as stale
- Raise alerts / surface in healthcheck

Automatic recovery occurs when:
- Provider quota resets
- Keys become usable again

---

## Internal APIs (Conceptual)

These APIs are **internal-only**.

Examples:
- Get latest rate
- Get all latest rates
- Get historical rates by time range

Consumers never access the database directly.

---

## Healthcheck & Dashboard

### Purpose
- Observability, not control
- Quick insight into system state

### Exposed on
- `/health` or `/healthcheck`
- Protected (internal network / auth)

### Displays
- Service status & uptime
- Last successful fetch time
- Data freshness
- External provider reachability
- API usage summary
- Active API key & rotation info
- Database connectivity

Example view:
```
Service: UP
Last Fetch: 10:07 UTC
Data Age: 12 minutes
API Calls Today: 24
Active Key: key-2
DB: OK
```

---

## Configuration & Security

- API keys stored securely (env / encrypted DB)
- No secrets in source code
- Profiles for local / staging / prod
- Healthcheck not publicly exposed

---

## Example: Scheduler (Minimal)

```kotlin
@Scheduled(cron = "0 0 * * * *")
fun fetchRates() {
    // Trigger rate fetch workflow
}
```

---

## Example: Entity (Simplified)

```kotlin
@Entity
class LatestExchangeRate(
    val baseCurrency: String,
    val targetCurrency: String,
    val rate: BigDecimal,
    val fetchedAt: Instant
)
```

---

## Operational Characteristics

- Low write volume
- Read-heavy on latest rates
- Predictable data growth
- Easy to back up and restore

---

## Future Extensions

- Multiple FX providers
- Provider failover
- Redis caching
- Cloud-managed database
- Event-based propagation

---

## Summary

This Exchange Rates service is:
- Simple in concept
- Strong in guarantees
- Safe for financial use cases
- Easy to operate
- Ready for production

It intentionally avoids over-engineering while covering real-world operational needs.
