package com.example.exchnage.domain.usecase

import com.example.exchnage.domain.model.Snapshot

data class FetchResult(
    val snapshot: Snapshot,
    val apiKeyId: Long?
)
