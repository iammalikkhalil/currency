package com.example.exchnage.health

import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.GetMapping

@Controller
class HealthDashboardController {
    @GetMapping("/healthcheck/dashboard")
    fun dashboard(): String {
        return "redirect:/healthcheck.html"
    }
}
