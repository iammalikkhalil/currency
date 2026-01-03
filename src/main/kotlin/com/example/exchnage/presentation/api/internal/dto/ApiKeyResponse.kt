package com.example.exchnage.presentation.api.internal.dto

import com.fasterxml.jackson.annotation.JsonProperty

data class ApiKeyResponse(
    @JsonProperty("id")
    val id: Long,
    @JsonProperty("provider_name")
    val providerName: String,
    @JsonProperty("status")
    val status: String,
    @JsonProperty("monthly_quota")
    val monthlyQuota: Int
)
