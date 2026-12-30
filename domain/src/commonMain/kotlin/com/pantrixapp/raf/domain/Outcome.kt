package com.pantrixapp.raf.domain

/** What something ended in: what was asked for, or why it is not to be had. */
sealed interface Outcome<out Value, out Failure> {
    data class Success<out Value>(val value: Value) : Outcome<Value, Nothing>

    data class Failed<out Failure>(val failure: Failure) : Outcome<Nothing, Failure>
}

/** The same outcome with something made of what was asked for. */
inline fun <Value, Failure, Other> Outcome<Value, Failure>.map(
    change: (Value) -> Other
): Outcome<Other, Failure> = when (this) {
    is Outcome.Success -> Outcome.Success(change(value))
    is Outcome.Failed -> this
}

/** Why the shop could not answer, in the words the screens act on. */
enum class ShopFailure {
    /** The device has no connection. */
    Offline,

    /** The server is there and cannot answer for now: too many requests, an outage, no answer in time. */
    Unavailable,

    /** The server answered that something went wrong in it. */
    Server,

    /** There is no such product. */
    NotFound
}

/** Where an answer came from. */
sealed interface Origin {
    /** The server, just now. */
    data object Server : Origin

    /** The copy kept on the device, and why the server was not the one to answer. */
    data class Device(val why: ShopFailure) : Origin
}

/** Something the shop was asked for, and where it came from. */
data class Fetched<out Value>(val value: Value, val source: Origin = Origin.Server)
