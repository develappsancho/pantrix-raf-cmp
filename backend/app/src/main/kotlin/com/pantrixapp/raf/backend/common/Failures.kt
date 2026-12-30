package com.pantrixapp.raf.backend.common

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.HttpRequestMethodNotSupportedException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.servlet.resource.NoResourceFoundException

/** What every failure is answered with. */
data class FailureAnswer(val message: String)

/** Something that was asked for and cannot be had. */
class Refusal(val status: HttpStatus, override val message: String) : RuntimeException(message)

fun notFound(what: String, id: String) = Refusal(HttpStatus.NOT_FOUND, "$what with id '$id' not found")

@RestControllerAdvice
class Failures {
    @ExceptionHandler(Refusal::class)
    fun refused(refusal: Refusal) = answer(refusal.status, refusal.message)

    @ExceptionHandler(HttpMessageNotReadableException::class)
    fun unreadable(ignored: HttpMessageNotReadableException) =
        answer(HttpStatus.BAD_REQUEST, "The body is not the JSON that is asked for")

    @ExceptionHandler(NoResourceFoundException::class)
    fun nowhere(failure: NoResourceFoundException) =
        answer(HttpStatus.NOT_FOUND, "Nothing is at '/${failure.resourcePath.removePrefix("/")}'")

    @ExceptionHandler(HttpRequestMethodNotSupportedException::class)
    fun otherMethod(failure: HttpRequestMethodNotSupportedException) =
        answer(HttpStatus.METHOD_NOT_ALLOWED, "'${failure.method}' is not answered here")

    private fun answer(status: HttpStatus, message: String) = ResponseEntity.status(status).body(FailureAnswer(message))
}
