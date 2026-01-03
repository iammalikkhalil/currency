package com.example.exchnage.presentation.api.internal.dto

import com.fasterxml.jackson.annotation.JsonProperty
import java.math.BigDecimal
import java.time.Instant

data class RatesResponse(
    @JsonProperty("status")
    val status: String = "success",
    @JsonProperty("request_id")
    val requestId: String,
    @JsonProperty("base_currency")
    val baseCurrency: String,
    @JsonProperty("updated_at")
    val updatedAt: Instant,
    @JsonProperty("ttl_seconds")
    val ttlSeconds: Long,
    @JsonProperty("source")
    val source: String,
    @JsonProperty("rates")
    val rates: Map<String, BigDecimal>
)
