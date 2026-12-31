package com.pantrixapp.raf.backend.common

import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.HttpStatus
import org.springframework.web.cors.CorsUtils
import org.springframework.web.servlet.HandlerInterceptor

/**
 * Holds an answer back for as long as it is asked to: `?delay=3000`. It is DummyJSON's own way to try a slow server,
 * and goes with every address.
 */
class SlowAnswers : HandlerInterceptor {
    override fun preHandle(request: HttpServletRequest, response: HttpServletResponse, handler: Any): Boolean {
        val asked = request.getParameter("delay")
        // What a browser asks first, whether it may ask, is not held back.
        if (asked.isNullOrBlank() || CorsUtils.isPreFlightRequest(request)) return true
        val millis = asked.toDoubleOrNull()?.takeIf { it >= 0 }
            ?: throw Refusal(HttpStatus.BAD_REQUEST, "Delay should be a positive number in milliseconds")
        if (millis > LONGEST) {
            throw Refusal(HttpStatus.BAD_REQUEST, "Delay should be less than 5 seconds (5000 milliseconds)")
        }
        Thread.sleep(millis.toLong())
        return true
    }

    private companion object {
        const val LONGEST = 5_000
    }
}
