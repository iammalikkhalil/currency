package com.example.exchnage.infrastructure.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.stereotype.Component

@Component
@ConfigurationProperties("exchange.fetch")
data class ExchangeFetchProperties(
    var enabled: Boolean = true,
    var frequency: String = "hourly",
    var jitterMinutes: JitterMinutes = JitterMinutes(),
    var jitterSeconds: JitterSeconds = JitterSeconds(),
    var timeoutSeconds: Long = 10,
    var retry: Retry = Retry()
) {
    fun resolveFixedDelayMs(): Long {
        return when (frequency.lowercase()) {
            "hourly" -> 3_600_000
            "daily" -> 86_400_000
            else -> 3_600_000
        }
    }

    data class JitterMinutes(
        var min: Int = 5,
        var max: Int = 15
    )

    data class JitterSeconds(
        var min: Int = 0,
        var max: Int = 59
    )

    data class Retry(
        var maxAttempts: Int = 2,
        var backoffSeconds: Long = 5
    )
}
