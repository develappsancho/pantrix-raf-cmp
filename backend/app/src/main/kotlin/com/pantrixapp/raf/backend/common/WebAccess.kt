package com.pantrixapp.raf.backend.common

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Configuration
import org.springframework.web.servlet.config.annotation.CorsRegistry
import org.springframework.web.servlet.config.annotation.InterceptorRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer

/** @property origins The addresses a browser may ask from. */
@ConfigurationProperties("raf")
data class RafProperties(val origins: List<String>)

/** Lets the web app in, which is opened from another address than the server's, and an answer be slow. */
@Configuration
class WebAccess(private val properties: RafProperties) : WebMvcConfigurer {
    override fun addCorsMappings(registry: CorsRegistry) {
        registry.addMapping("/**")
            .allowedOriginPatterns(*properties.origins.toTypedArray())
            .allowedMethods("GET", "POST", "PUT")
            .maxAge(ASKED_AGAIN_SECONDS)
    }

    override fun addInterceptors(registry: InterceptorRegistry) {
        registry.addInterceptor(SlowAnswers())
    }

    private companion object {
        /** How long a browser remembers that it was let in. */
        const val ASKED_AGAIN_SECONDS = 3600L
    }
}
