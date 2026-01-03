## Architecture Overview

This project is organized into four layers:

```
src/main/kotlin/com/example/exchnage/
  presentation/   -> Controllers, API DTOs, security config
  domain/         -> Core models, use cases, services, interfaces
  data/           -> JPA repositories + remote client implementations
  infrastructure/ -> Spring configs, schedulers, utilities
```

### Key Flows
- Scheduler triggers rate fetch -> external provider -> save snapshot -> update latest rates.
- API key usage is tracked per time window and used for rotation.
- Healthcheck aggregates status from DB + scheduler state + config.

### Dependency Direction
- presentation -> domain
- domain -> (interfaces only)
- data implements domain interfaces
- infrastructure provides configuration and scheduling
