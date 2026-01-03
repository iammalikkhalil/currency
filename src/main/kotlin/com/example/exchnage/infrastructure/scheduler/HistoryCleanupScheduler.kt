package com.example.exchnage.infrastructure.scheduler

import com.example.exchnage.domain.usecase.CleanupHistoryUseCase
import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component

@Component
class HistoryCleanupScheduler(
    private val cleanupHistoryUseCase: CleanupHistoryUseCase
) {
    private val logger = LoggerFactory.getLogger(HistoryCleanupScheduler::class.java)

    @Scheduled(cron = "0 0 3 * * *")
    fun scheduledCleanup() {
        try {
            logger.info("Starting history cleanup job")
            cleanupHistoryUseCase.cleanup()
        } catch (ex: Exception) {
            logger.error("History cleanup failed", ex)
        }
    }
}
