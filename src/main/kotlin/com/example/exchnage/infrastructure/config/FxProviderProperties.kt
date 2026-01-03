package com.example.exchnage.infrastructure.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties("provider.fx")
data class FxProviderProperties(
    var name: String = "open-exchange-rates",
    var baseUrl: String = "https://openexchangerates.org/api",
    var endpoints: Endpoints = Endpoints(),
    var timeoutSeconds: Long = 10,
    var appId: String? = null
) {
    data class Endpoints(
        var latest: String = "/latest.json"
    )
}
