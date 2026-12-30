package com.pantrixapp.raf.backend

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication
import org.springframework.context.annotation.Bean
import java.time.Clock

/**
 * The shop's server. It answers at the paths of DummyJSON and in its shapes, so that either can stand in for the other
 * by the address alone. It has no database, and keeps nothing of what it is told.
 */
@SpringBootApplication
@ConfigurationPropertiesScan
class RafBackend {
    @Bean
    fun clock(): Clock = Clock.systemUTC()
}

fun main(args: Array<String>) {
    runApplication<RafBackend>(*args)
}
