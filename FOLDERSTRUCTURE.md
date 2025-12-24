com.example.exchangerates
│
├── ExchangeRatesApplication.kt
│
├── config/
│   ├── AppConfig.kt
│   ├── JacksonConfig.kt
│   ├── SchedulerConfig.kt
│   ├── WebClientConfig.kt
│   ├── SecurityConfig.kt
│
├── common/
│   ├── clock/
│   │   └── SystemClock.kt
│   ├── exceptions/
│   │   ├── ExternalApiException.kt
│   │   ├── KeyExhaustedException.kt
│   ├── util/
│   │   └── JitterUtil.kt
│
├── provider/
│   ├── fx/
│   │   ├── FxProviderClient.kt
│   │   ├── OpenExchangeRatesClient.kt
│   │   ├── dto/
│   │   │   └── FxRateResponse.kt
│   │   └── config/
│   │       └── FxProviderProperties.kt
│
├── rates/
│   ├── domain/
│   │   ├── LatestRate.kt
│   │   ├── RateHistory.kt
│   │   └── Snapshot.kt
│   │
│   ├── repository/
│   │   ├── LatestRateRepository.kt
│   │   ├── RateHistoryRepository.kt
│   │
│   ├── service/
│   │   ├── RateFetchService.kt
│   │   ├── RatePersistenceService.kt
│   │   ├── RateQueryService.kt
│   │
│   └── scheduler/
│       └── RateFetchScheduler.kt
│
├── apikeys/
│   ├── domain/
│   │   ├── ApiKey.kt
│   │   ├── ApiKeyUsage.kt
│   │
│   ├── repository/
│   │   ├── ApiKeyRepository.kt
│   │   ├── ApiKeyUsageRepository.kt
│   │
│   └── service/
│       ├── ApiKeySelector.kt
│       ├── ApiKeyUsageTracker.kt
│       └── ApiKeyRotationService.kt
│
├── health/
│   ├── HealthController.kt
│   ├── HealthService.kt
│   └── dto/
│       └── HealthStatusResponse.kt
│
└── api/
    └── internal/
        ├── RatesController.kt
        └── dto/
            ├── LatestRateResponse.kt
            └── HistoricalRateResponse.kt