package com.example.exchnage.presentation.security

import jakarta.validation.constraints.NotBlank
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.validation.annotation.Validated

@Validated
@ConfigurationProperties("security")
data class SecurityProperties(
    @field:NotBlank
    var internalToken: String = ""
)
