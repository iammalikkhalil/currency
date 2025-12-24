package com.example.exchnage.health

import com.example.exchnage.health.dto.HealthcheckResponse
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class HealthController(
    private val healthService: HealthService
) {

    @GetMapping("/healthcheck")
    fun healthcheck(): HealthcheckResponse {
        return healthService.getStatus()
    }
}
