package com.pantrixapp.raf.backend.customer

import org.springframework.stereotype.Component
import tools.jackson.core.JacksonException
import tools.jackson.databind.json.JsonMapper
import tools.jackson.module.kotlin.readValue
import java.security.MessageDigest
import java.security.SecureRandom
import java.time.Clock
import java.time.Duration
import java.util.Base64
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/**
 * What a customer who is in is known by: a JSON web token, as DummyJSON gives. The server keeps none of them. It signs
 * them with a secret it makes as it begins, so that one from before a restart opens nothing.
 */
@Component
class SignInKeys(private val mapper: JsonMapper, private val clock: Clock) {
    enum class Kind {
        /** Says who asks. */
        Access,

        /** Brings a new pair, and nothing else. */
        Refresh
    }

    /** @property iat When it was made, and [exp] when it is over, in seconds. */
    private data class Claims(val id: Int, val username: String, val iat: Long, val exp: Long)

    private val secrets = Kind.entries.associateWith { ByteArray(SECRET_BYTES).also(SecureRandom()::nextBytes) }

    fun make(customer: Customer, kind: Kind, life: Duration): String {
        val now = clock.instant()
        val claims = Claims(customer.id, customer.username, now.epochSecond, now.plus(life).epochSecond)
        val signed = "$HEAD.${encoded(mapper.writeValueAsBytes(claims))}"
        return "$signed.${encoded(sign(signed, kind))}"
    }

    /** The number of the customer a key belongs to, or null where it is none of this server's, or is over. */
    fun read(key: String, kind: Kind): Int? {
        val (signed, signature) = key.substringBeforeLast('.') to key.substringAfterLast('.')
        val isOurs = MessageDigest.isEqual(encoded(sign(signed, kind)).toByteArray(), signature.toByteArray())
        val claims = if (isOurs) claimsOf(signed.substringAfter('.')) else null
        return claims?.takeIf { it.exp > clock.instant().epochSecond }?.id
    }

    private fun claimsOf(text: String): Claims? = try {
        mapper.readValue<Claims>(Base64.getUrlDecoder().decode(text))
    } catch (_: JacksonException) {
        null
    } catch (_: IllegalArgumentException) {
        null
    }

    private fun sign(text: String, kind: Kind): ByteArray =
        Mac.getInstance(WAY).apply { init(SecretKeySpec(secrets.getValue(kind), WAY)) }.doFinal(text.toByteArray())

    private companion object {
        const val WAY = "HmacSHA256"
        const val SECRET_BYTES = 32
        val HEAD = encoded("""{"alg":"HS256","typ":"JWT"}""".toByteArray())

        fun encoded(bytes: ByteArray): String = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
    }
}
