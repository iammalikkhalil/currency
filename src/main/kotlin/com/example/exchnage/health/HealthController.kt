package com.example.exchnage.health

import com.example.exchnage.config.HealthcheckProperties
import com.example.exchnage.health.dto.HealthcheckResponse
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException
import org.springframework.http.HttpStatus

@RestController
class HealthController(
    private val healthService: HealthService,
    private val healthcheckProperties: HealthcheckProperties
) {

    @GetMapping("/healthcheck")
    fun healthcheck(): HealthcheckResponse {
        if (!healthcheckProperties.enabled) {
            throw ResponseStatusException(HttpStatus.NOT_FOUND)
        }
        return healthService.getStatus()
    }
}
