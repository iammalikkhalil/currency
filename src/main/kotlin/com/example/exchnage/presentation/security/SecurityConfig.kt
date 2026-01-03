package com.example.exchnage.presentation.security

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter

@Configuration
class SecurityConfig(
    private val internalTokenAuthFilter: InternalTokenAuthFilter
) {
    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
        return http
            .csrf { it.disable() }
            .formLogin { it.disable() }
            .httpBasic { it.disable() }
            .sessionManagement { it.sessionCreationPolicy(SessionCreationPolicy.STATELESS) }
            .authorizeHttpRequests {
                it.requestMatchers(
                    "/healthcheck",
                    "/healthcheck/**",
                    "/healthcheck.html"
                ).permitAll()
                it.requestMatchers("/internal/**").hasRole("INTERNAL")
                it.anyRequest().permitAll()
            }
            .addFilterBefore(internalTokenAuthFilter, UsernamePasswordAuthenticationFilter::class.java)
            .build()
    }
}
