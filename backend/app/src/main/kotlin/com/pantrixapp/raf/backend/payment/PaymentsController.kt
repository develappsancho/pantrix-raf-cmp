package com.pantrixapp.raf.backend.payment

import com.fasterxml.jackson.annotation.JsonInclude
import com.pantrixapp.raf.backend.common.Refusal
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

/**
 * The bank of a sample shop. DummyJSON has none: it has an address that answers with the status it names, and the shop
 * pays there. 200 is a yes, and 402 a no. The shop's stockroom asks it for a failure too, in place of something else.
 *
 * What is sent along is a test card. It is not read, and stands in no log.
 */
@RestController
@RequestMapping("/http")
class PaymentsController {
    @RequestMapping("/{status}")
    fun answer(@PathVariable status: String): ResponseEntity<BankAnswer> {
        // DummyJSON calls a status it does not know a failure of its own.
        val number = status.toIntOrNull()
            ?: throw Refusal(HttpStatus.INTERNAL_SERVER_ERROR, "Status code '$status' is invalid")
        val known = HttpStatus.resolve(number)
            ?: throw Refusal(HttpStatus.INTERNAL_SERVER_ERROR, "Status code '$status' is not supported")
        val answer = ResponseEntity.status(known)
        return if (known == HttpStatus.NO_CONTENT) answer.build() else answer.body(BankAnswer(known))
    }
}

/** What DummyJSON says of a status: its name alone where it is a success, and otherwise in the form of RFC 9457 too. */
@JsonInclude(JsonInclude.Include.NON_NULL)
data class BankAnswer(
    val status: Int,
    val message: String,
    val title: String? = null,
    val type: String? = null,
    val detail: String? = null
) {
    constructor(status: HttpStatus) : this(
        status = status.value(),
        message = status.reasonPhrase,
        title = status.reasonPhrase.takeIf { status.isError },
        type = "about:blank".takeIf { status.isError },
        detail = status.reasonPhrase.takeIf { status.isError }
    )
}
