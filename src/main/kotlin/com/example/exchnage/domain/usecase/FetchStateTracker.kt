package com.example.exchnage.domain.usecase

import java.time.Instant
import java.util.concurrent.atomic.AtomicReference
import org.springframework.stereotype.Component

@Component
class FetchStateTracker {
    private val lastFetchAt = AtomicReference<Instant?>(null)
    private val lastSnapshotId = AtomicReference<String?>(null)
    private val lastApiKeyId = AtomicReference<Long?>(null)
    private val lastErrorMessage = AtomicReference<String?>(null)
    private val lastErrorAt = AtomicReference<Instant?>(null)

    fun recordSuccess(snapshotId: String, fetchedAt: Instant, apiKeyId: Long?) {
        lastFetchAt.set(fetchedAt)
        lastSnapshotId.set(snapshotId)
        lastApiKeyId.set(apiKeyId)
        lastErrorMessage.set(null)
        lastErrorAt.set(null)
    }

    fun recordFailure(message: String, failedAt: Instant = Instant.now()) {
        lastErrorMessage.set(message)
        lastErrorAt.set(failedAt)
    }

    fun getLastFetchAt(): Instant? = lastFetchAt.get()

    fun getLastSnapshotId(): String? = lastSnapshotId.get()

    fun getLastApiKeyId(): Long? = lastApiKeyId.get()

    fun getLastErrorMessage(): String? = lastErrorMessage.get()

    fun getLastErrorAt(): Instant? = lastErrorAt.get()
}
