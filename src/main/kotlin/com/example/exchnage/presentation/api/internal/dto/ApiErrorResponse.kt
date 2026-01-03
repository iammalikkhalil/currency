package com.example.exchnage.presentation.api.internal.dto

import com.fasterxml.jackson.annotation.JsonProperty

data class ApiErrorResponse(
    @JsonProperty("status")
    val status: String = "error",
    @JsonProperty("request_id")
    val requestId: String,
    @JsonProperty("error")
    val error: ApiError
)
