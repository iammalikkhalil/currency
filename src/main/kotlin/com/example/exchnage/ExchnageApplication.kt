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
    val dotenvToken = dotenv["INTERNAL_TOKEN"]
    if (!dotenvToken.isNullOrBlank() && System.getenv("INTERNAL_TOKEN").isNullOrBlank()) {
        System.setProperty("INTERNAL_TOKEN", dotenvToken)
    }
    runApplication<ExchnageApplication>(*args)
}
