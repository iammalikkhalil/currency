package com.example.exchnage

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication

@SpringBootApplication
@ConfigurationPropertiesScan
class ExchnageApplication

fun main(args: Array<String>) {
    runApplication<ExchnageApplication>(*args)
}
