package com.example.exchnage.infrastructure.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties("api-keys")
data class ApiKeysProperties(
    var rotation: Rotation = Rotation(),
    var usageTracking: UsageTracking = UsageTracking()
) {
    data class Rotation(
        var enabled: Boolean = true,
        var strategy: String = "usage-aware",
        var softLimitPercent: Int = 70,
        var hardLimitPercent: Int = 85
    )

    data class UsageTracking(
        var enabled: Boolean = true,
        var window: String = "monthly"
    )
}
