package com.pantrixapp.raf.domain

/**
 * One of the sample customers the shop is walked as.
 *
 * @property tone The colour the customer is marked with.
 * @property username What the shop's server calls the customer, or null before the first time they signed in.
 */
data class Customer(
    val id: Int,
    val name: String,
    val kind: Kind,
    val tone: BayTone,
    val username: String? = null
) {
    /** What the customer is like, which is what tells them apart in Pantrix Console. */
    enum class Kind {
        /** Buys often. */
        Frequent,

        /** Has bought nothing yet. */
        New,

        /** Leaves the cart halfway. */
        Leaver,

        /** Has not been here for long. */
        Away
    }

    val firstName: String get() = name.substringBefore(' ')

    /** `EJ` for Emily Johnson. */
    val initials: String get() = name.split(' ').mapNotNull { it.firstOrNull() }.take(2).joinToString("")
}

/** A customer one can sign in as, with what is said of them. */
data class CustomerOffer(val customer: Customer, val orderCount: Int = 0)
