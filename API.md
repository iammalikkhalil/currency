## Internal API Docs

All `/internal/**` endpoints require:
```
X-Internal-Token: <INTERNAL_TOKEN>
```

### Get Latest Rates
`GET /internal/rates/latest`

Query params:
- `base` (optional)
- `target` (optional)

Example:
```
curl -H "X-Internal-Token: $INTERNAL_TOKEN" \
  "http://localhost:8083/internal/rates/latest?base=USD"
```

### Get Historical Rates
`GET /internal/rates/history`

Query params:
- `base` (required)
- `target` (required)
- `from` (ISO-8601 Instant)
- `to` (ISO-8601 Instant)

Example:
```
curl -H "X-Internal-Token: $INTERNAL_TOKEN" \
  "http://localhost:8083/internal/rates/history?base=USD&target=EUR&from=2026-01-01T00:00:00Z&to=2026-01-02T00:00:00Z"
```

### Create API Key
`POST /internal/api-keys`

Body:
```
{
  "providerName": "open-exchange-rates",
  "apiKey": "your-key",
  "monthlyQuota": 100000,
  "status": "ACTIVE"
}
```
