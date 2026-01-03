## Configuration

Configuration is read from `.env` (via dotenv) or environment variables.

Required:
- `INTERNAL_TOKEN` (header auth for `/internal/**`)
- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`

Optional:
- `FX_APP_ID` (provider fallback key)
- `FX_BASE_URL`

### application.yml bindings
```
security:
  internal-token: ${INTERNAL_TOKEN:}

spring:
  datasource:
    url: ${DB_URL:jdbc:postgresql://localhost:5432/exchange_rates}
    username: ${DB_USERNAME:}
    password: ${DB_PASSWORD:}

provider:
  fx:
    base-url: ${FX_BASE_URL:https://openexchangerates.org/api}
    app-id: ${FX_APP_ID:}
```

### History Retention
```
exchange:
  history:
    retention-days: 7
```
