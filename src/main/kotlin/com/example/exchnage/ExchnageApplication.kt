package com.example.exchnage

import io.github.cdimascio.dotenv.Dotenv
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication

@SpringBootApplication
@ConfigurationPropertiesScan
class ExchnageApplication

fun main(args: Array<String>) {
    val dotenv = Dotenv.configure()
        .ignoreIfMissing()
        .load()
    val keys = listOf(
        "INTERNAL_TOKEN",
        "DB_URL",
        "DB_USERNAME",
        "DB_PASSWORD",
        "FX_APP_ID",
        "FX_BASE_URL"
    )
    keys.forEach { key ->
        val value = dotenv[key]
        if (!value.isNullOrBlank() && System.getenv(key).isNullOrBlank()) {
            System.setProperty(key, value)
        }
    }
    runApplication<ExchnageApplication>(*args)
}
