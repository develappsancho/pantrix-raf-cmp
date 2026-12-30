package com.pantrixapp.raf.backend.customer

import com.pantrixapp.raf.backend.catalogue.ListQuestion
import com.pantrixapp.raf.backend.catalogue.with
import com.pantrixapp.raf.backend.common.Refusal
import com.pantrixapp.raf.backend.common.notFound
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import tools.jackson.databind.json.JsonMapper
import tools.jackson.databind.node.ObjectNode
import java.time.Duration

/**
 * The customers, and coming in as one of them. What is sent and what is answered here stands in no log.
 *
 * Its words are DummyJSON's, in what it refuses too.
 */
@RestController
class CustomersController(
    private val customers: Customers,
    private val keys: SignInKeys,
    private val mapper: JsonMapper
) {
    /** A customer, with the password they come in with: they are samples, and this is what one asks it for. */
    @GetMapping("/users/{id}")
    fun customer(@PathVariable id: String, @RequestParam(required = false) select: String?): ObjectNode {
        val number = id.toIntOrNull() ?: throw Refusal(HttpStatus.BAD_REQUEST, "Invalid user id '$id'")
        val customer = customers.find(number) ?: throw notFound("User", id)
        val answer = mapper.valueToTree<ObjectNode>(customer).put("password", customers.passwordOf(customer))
        return answer.with(ListQuestion.fieldsOf(select))
    }

    @PostMapping("/auth/login")
    fun signIn(@RequestBody asked: SignInRequest): ObjectNode {
        if (asked.username.isNullOrEmpty() || asked.password.isNullOrEmpty()) {
            throw Refusal(HttpStatus.BAD_REQUEST, "Username and password required")
        }
        val customer = customers.letIn(asked.username, asked.password)
            ?: throw Refusal(HttpStatus.BAD_REQUEST, "Invalid credentials")
        val pair = mapper.valueToTree<ObjectNode>(pairFor(customer, asked.expiresInMins))
        return pair.setAll(mapper.valueToTree<ObjectNode>(customer))
    }

    /** Who a key belongs to. */
    @GetMapping("/auth/me")
    fun me(@RequestHeader(HttpHeaders.AUTHORIZATION, required = false) authorization: String?): Customer {
        val key = authorization?.removePrefix("Bearer ")?.takeIf { it.isNotBlank() }
            ?: throw Refusal(HttpStatus.UNAUTHORIZED, "Access Token is required")
        return customerOf(key, SignInKeys.Kind.Access)
            ?: throw Refusal(HttpStatus.UNAUTHORIZED, "Invalid/Expired Token!")
    }

    @PostMapping("/auth/refresh")
    fun renew(@RequestBody asked: RenewRequest): KeyPair {
        val key = asked.refreshToken?.takeIf { it.isNotEmpty() }
            ?: throw Refusal(HttpStatus.UNAUTHORIZED, "Refresh token required")
        val customer = customerOf(key, SignInKeys.Kind.Refresh)
            ?: throw Refusal(HttpStatus.FORBIDDEN, "Invalid refresh token")
        return pairFor(customer, asked.expiresInMins)
    }

    private fun customerOf(key: String, kind: SignInKeys.Kind) = keys.read(key, kind)?.let(customers::find)

    private fun pairFor(customer: Customer, minutes: Long?) = KeyPair(
        accessToken = keys.make(
            customer,
            SignInKeys.Kind.Access,
            Duration.ofMinutes(minutes?.takeIf { it in 1..LONGEST_MINUTES } ?: USUAL_MINUTES)
        ),
        refreshToken = keys.make(customer, SignInKeys.Kind.Refresh, RefreshLife)
    )

    private companion object {
        const val USUAL_MINUTES = 60L
        const val LONGEST_MINUTES = 30L * 24 * 60
        val RefreshLife: Duration = Duration.ofDays(30)
    }
}

// No data classes: one of those writes all it holds as it is put into words.

/** @property expiresInMins How long the key says who asks. */
class SignInRequest(val username: String?, val password: String?, val expiresInMins: Long?)

class RenewRequest(val refreshToken: String?, val expiresInMins: Long?)

class KeyPair(val accessToken: String, val refreshToken: String)
