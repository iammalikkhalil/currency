package com.example.exchnage.presentation.api.internal.dto

import com.fasterxml.jackson.annotation.JsonProperty

data class ApiError(
    @JsonProperty("code")
    val code: String,
    @JsonProperty("message")
    val message: String
)
