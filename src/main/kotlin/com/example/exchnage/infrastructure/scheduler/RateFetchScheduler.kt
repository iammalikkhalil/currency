package com.example.exchnage.infrastructure.scheduler

import com.example.exchnage.domain.exception.ExternalApiException
import com.example.exchnage.domain.exception.KeyExhaustedException
import com.example.exchnage.infrastructure.util.JitterUtil
import com.example.exchnage.infrastructure.config.ExchangeFetchProperties
import com.example.exchnage.domain.usecase.FetchStateTracker
import com.example.exchnage.domain.usecase.RateFetchService
import com.example.exchnage.domain.usecase.RatePersistenceService
import java.time.Duration
import java.time.Instant
import java.util.concurrent.atomic.AtomicBoolean
import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component

@Component
class RateFetchScheduler(
    private val fetchProperties: ExchangeFetchProperties,
    private val rateFetchService: RateFetchService,
    private val ratePersistenceService: RatePersistenceService,
    private val fetchStateTracker: FetchStateTracker
) {
    private val running = AtomicBoolean(false)
    private val logger = LoggerFactory.getLogger(RateFetchScheduler::class.java)

    @Scheduled(fixedDelayString = "#{@exchangeFetchProperties.resolveFixedDelayMs()}")
    fun scheduledFetch() {
        logger.info("Scheduler tick")
        if (!fetchProperties.enabled) {
            logger.info("Fetch disabled via config")
            return
        }

        if (!running.compareAndSet(false, true)) {
            logger.warn("Previous fetch still running, skipping this tick")
            return
        }

        try {
            logger.info("Starting fetch cycle")
            val jitterMinutes = JitterUtil.randomMinutes(
                fetchProperties.jitterMinutes.min,
                fetchProperties.jitterMinutes.max
            )
            val jitterSeconds = JitterUtil.randomSeconds(
                fetchProperties.jitterSeconds.min,
                fetchProperties.jitterSeconds.max
            )

            if (jitterMinutes > 0 || jitterSeconds > 0) {
                logger.info("Applying jitter: {} minutes {} seconds", jitterMinutes, jitterSeconds)
                val totalDelay = Duration.ofMinutes(jitterMinutes).plusSeconds(jitterSeconds)
                Thread.sleep(totalDelay.toMillis())
            }

            val result = rateFetchService.fetchLatestSnapshot()
            logger.info("Snapshot fetched at {}", result.snapshot.fetchedAt)
            val snapshotId = ratePersistenceService.persistSnapshot(result.snapshot)
            logger.info("Snapshot persisted with id {}", snapshotId)
            fetchStateTracker.recordSuccess(snapshotId, result.snapshot.fetchedAt, result.apiKeyId)
            logger.info("Fetch state updated at {}", Instant.now())
        } catch (ex: KeyExhaustedException) {
            logger.warn("Rate fetch skipped: {}", ex.message)
            fetchStateTracker.recordFailure(ex.message ?: "All API keys exhausted")
        } catch (ex: ExternalApiException) {
            logger.warn("Rate fetch failed: {}", ex.message)
            fetchStateTracker.recordFailure(ex.message ?: "Provider error")
        } catch (ex: Exception) {
            logger.error("Unexpected fetch error", ex)
            fetchStateTracker.recordFailure("Unexpected fetch error")
        } finally {
            running.set(false)
            logger.info("Fetch cycle complete")
        }
    }
}
