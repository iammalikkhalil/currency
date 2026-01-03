package com.example.exchnage.presentation.health

import com.example.exchnage.infrastructure.config.HealthcheckProperties
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.server.ResponseStatusException

@Controller
class HealthDashboardController(
    private val healthcheckProperties: HealthcheckProperties
) {
    @GetMapping("/healthcheck/dashboard")
    fun dashboard(): String {
        if (!healthcheckProperties.enabled || !healthcheckProperties.exposeDashboard) {
            throw ResponseStatusException(HttpStatus.NOT_FOUND)
        }
        return "redirect:/healthcheck.html"
    }
}
