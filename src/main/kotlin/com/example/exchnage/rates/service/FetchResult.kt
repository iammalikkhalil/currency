package com.example.exchnage.rates.service

import com.example.exchnage.rates.domain.Snapshot

data class FetchResult(
    val snapshot: Snapshot,
    val apiKeyId: Long?
)
