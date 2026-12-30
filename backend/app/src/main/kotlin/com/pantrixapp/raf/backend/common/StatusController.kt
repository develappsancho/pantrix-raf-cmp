package com.pantrixapp.raf.backend.common

import org.springframework.http.HttpMethod
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

/** DummyJSON's own way to ask whether it is there. */
@RestController
class StatusController {
    @GetMapping("/test")
    fun test(method: HttpMethod) = StatusAnswer(status = "ok", method = method.name())
}

data class StatusAnswer(val status: String, val method: String)
