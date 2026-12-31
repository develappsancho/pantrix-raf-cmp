package com.pantrixapp.raf.domain

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.toInstant
import kotlin.time.Instant

// What the previews and the tests show. No page of the app names it, so it is in no app that is handed out.

/** A product for a test or a preview: the one that is asked for, and nothing said about the rest. */
fun sampleProduct(
    id: Int = 47,
    name: String = "Table lamp",
    shortName: String = name,
    category: ProductCategory = ProductCategory.Home,
    cents: Int = 4999,
    rating: Double = 3.55,
    stock: Int = 9,
    aspect: Float = 0.417f,
    tone: BayTone = BayTone.Butter,
    rank: Int = 0,
    reviews: List<Review> = emptyList(),
    facts: ProductFacts = ProductFacts()
): Product = Product(
    id = ProductId(id),
    name = name,
    shortName = shortName,
    summary = "A carved base and a fabric shade give your reading corner a warm light. The bulb is not included.",
    category = category,
    price = Money(cents),
    rating = rating,
    stock = stock,
    photo = ProductPhoto(large = "https://cdn.example.test/$id.webp", aspect = aspect),
    tone = tone,
    rank = rank,
    reviews = reviews,
    facts = facts
)

/** The lamp as its page gets it: with what was written about it, and its measures. */
fun sampleLamp(stock: Int = 9): Product {
    val day = Instant.parse("2025-04-30T12:00:00Z")
    return sampleProduct(
        stock = stock,
        reviews = listOf(
            Review("Benjamin Foster", 5, "Excellent quality!", day),
            Review("Sophia Jones", 3, "Would not recommend!", day),
            Review("Natalie Harris", 5, "Awesome product!", day)
        ),
        facts = ProductFacts(
            width = 8.98,
            height = 13.41,
            depth = 5.65,
            weight = 4.0,
            warranty = Warranty.Months(3),
            returns = Returns.Days(90)
        )
    )
}

/** The products of the weekly shelf, in its order. */
val sampleShelf: List<Product> = listOf(
    sampleProduct(47),
    sampleProduct(46, "Plant pot", cents = 1499, stock = 59, aspect = 1.046f),
    sampleKitchen(49, "Black mug", cents = 599, stock = 75, aspect = 1.13f),
    sampleKitchen(71, "Pot", cents = 3999, stock = 40, aspect = 1.625f),
    sampleKitchen(60, "Grater", cents = 1099, stock = 84, aspect = 0.539f),
    sampleKitchen(54, "Citrus squeezer", "Squeezer", cents = 899, stock = 22, aspect = 1.241f),
    sampleKitchen(73, "Spice rack", cents = 1999, stock = 79, aspect = 0.671f),
    sampleProduct(45, "Plant on a stand", "Plant", cents = 3999, stock = 28, aspect = 0.479f),
    sampleKitchen(52, "Carbon steel wok", cents = 2999, stock = 40, aspect = 2.951f),
    sampleKitchen(65, "Lunch box", cents = 1299, stock = 94, aspect = 0.485f),
    sampleKitchen(77, "Peeler", cents = 599, stock = 35, aspect = 0.617f)
)

/** What stands in [sampleCart], as the shop has it. */
val sampleBought: List<Product> = listOf(
    sampleProduct(47),
    sampleKitchen(49, "Black mug", cents = 599, stock = 75, aspect = 1.13f, tone = BayTone.Coral),
    sampleKitchen(53, "Chopping board", cents = 1299, stock = 14, aspect = 1.648f, tone = BayTone.Sky)
)

/** A lamp, two mugs and a board. */
val sampleCart: Cart = Cart(
    listOf(
        Cart.Line(ProductId(47), Money(4999), quantity = 1),
        Cart.Line(ProductId(49), Money(599), quantity = 2),
        Cart.Line(ProductId(53), Money(1299), quantity = 1)
    )
)

val sampleHome: Address = Address("home", Address.Kind.Home, "Sample home", "12 Plane Street, flat 4")
val sampleWork: Address = Address("work", Address.Kind.Work, "Sample work", "40 Mill Road, 3rd floor")

val sampleCard: SavedCard = SavedCard("1200", "1200", CardExpiry(month = 8, year = 2029), BayTone.Butter)
val sampleDeclinedCard: SavedCard =
    SavedCard("0002", "0002", CardExpiry(month = 12, year = 2030), BayTone.Lilac, wasDeclined = true)

/** The sample cart, bought on the 26th of December 2026, a Saturday. */
val sampleOrder: Order = Order(
    id = "RF-2612-01",
    placedAt = Instant.parse("2026-12-26T08:00:00Z"),
    arrivesOn = LocalDate(2026, 12, 30),
    lines = sampleCart.lines,
    bill = Bill(sampleCart),
    address = sampleHome,
    payment = Order.Payment.Card(lastFour = "0002")
)

/** A time of December 2026 where the device is. */
fun sampleTime(day: Int, hour: Int = 10, minute: Int = 0): Instant =
    LocalDateTime(2026, 12, day, hour, minute).toInstant(deviceZone())

/**
 * The orders as the boards have them: one on its way on the 26th of December, and two that came. The last has one
 * product more than on its board: the page shows three, and how many more there are.
 */
val sampleOrders: List<Order> = listOf(
    sampleOrderOf("RF-2612-01", sampleTime(26, 8, 42), listOf(47 to 4999, 49 to 599, 53 to 1299), twice = 49),
    sampleOrderOf("RF-1812-03", sampleTime(18, 15, 5), listOf(71 to 3999, 73 to 1999)),
    sampleOrderOf(
        "RF-0712-02",
        sampleTime(7, 20, 30),
        listOf(46 to 1499, 77 to 599, 60 to 1099, 54 to 899),
        payment = Order.Payment.OnDelivery
    )
)

/** @param twice The product there are two of. */
private fun sampleOrderOf(
    id: String,
    placedAt: Instant,
    lines: List<Pair<Int, Int>>,
    twice: Int? = null,
    payment: Order.Payment = Order.Payment.Card(lastFour = "1200")
): Order {
    val cart = Cart(
        lines.map { (product, cents) -> Cart.Line(ProductId(product), Money(cents), if (product == twice) 2 else 1) }
    )
    return Order(id, placedAt, Order.arrival(placedAt), cart.lines, Bill(cart), sampleHome, payment)
}

private fun sampleKitchen(
    id: Int,
    name: String,
    shortName: String = name,
    cents: Int,
    stock: Int,
    aspect: Float,
    tone: BayTone = BayTone.Butter
): Product =
    sampleProduct(id, name, shortName, ProductCategory.Kitchen, cents, stock = stock, aspect = aspect, tone = tone)

val sampleCustomer: Customer =
    Customer(1, "Emily Johnson", Customer.Kind.Frequent, BayTone.Sage, username = "emilys")
val sampleNewcomer: Customer = Customer(2, "Michael Williams", Customer.Kind.New, BayTone.Sky)

/** The four customers one can be, with what each has bought. */
val sampleOffers: List<CustomerOffer> = listOf(
    CustomerOffer(sampleCustomer, orderCount = 3),
    CustomerOffer(sampleNewcomer),
    CustomerOffer(Customer(3, "Sophia Brown", Customer.Kind.Leaver, BayTone.Coral)),
    CustomerOffer(Customer(4, "James Davis", Customer.Kind.Away, BayTone.Lilac), orderCount = 1)
)

/** What the shop's list begins with: the lamp, and fifteen things for the kitchen. */
val sampleCatalog: List<Product> = listOf(sampleProduct(47)) + listOf(
    sampleProduct(71, "Pot", cents = 3999, rating = 3.22, stock = 40, aspect = 1.625f, tone = BayTone.Sage),
    sampleProduct(54, "Citrus squeezer", cents = 899, rating = 4.63, stock = 22, aspect = 1.241f, tone = BayTone.Coral),
    sampleProduct(73, "Spice rack", cents = 1999, rating = 4.87, stock = 79, aspect = 0.671f, tone = BayTone.Sky),
    sampleProduct(
        52,
        "Carbon steel wok",
        cents = 2999,
        rating = 4.05,
        stock = 40,
        aspect = 2.951f,
        tone = BayTone.Butter
    ),
    sampleProduct(65, "Lunch box", cents = 1299, rating = 4.93, stock = 94, aspect = 0.485f, tone = BayTone.Lilac),
    sampleProduct(62, "Ice cube tray", cents = 599, rating = 4.71, stock = 13, aspect = 1.672f, tone = BayTone.Sage),
    sampleProduct(61, "Hand blender", cents = 3499, rating = 3.86, stock = 84, aspect = 1.52f, tone = BayTone.Butter),
    sampleProduct(77, "Peeler", cents = 599, rating = 4.24, stock = 35, aspect = 0.617f, tone = BayTone.Sky),
    sampleProduct(60, "Grater", cents = 1099, rating = 3.21, stock = 84, aspect = 0.539f, tone = BayTone.Lilac),
    sampleProduct(49, "Black mug", cents = 599, rating = 4.46, stock = 75, aspect = 1.13f, tone = BayTone.Coral),
    sampleProduct(53, "Chopping board", cents = 1299, rating = 3.7, stock = 14, aspect = 1.648f, tone = BayTone.Sky),
    sampleProduct(70, "Red tongs", cents = 699, rating = 4.42, stock = 82, aspect = 2.041f, tone = BayTone.Sage),
    sampleProduct(64, "Knife", cents = 1499, rating = 3.26, stock = 7, aspect = 1.072f, tone = BayTone.Coral),
    sampleProduct(68, "Pan", cents = 2499, rating = 2.79, stock = 90, aspect = 2.392f, tone = BayTone.Sky),
    sampleProduct(75, "Tray", cents = 1699, rating = 4.62, stock = 71, aspect = 2.2f, tone = BayTone.Butter)
).mapIndexed { place, product ->
    product.copy(
        shortName = product.name.replace("Citrus squeezer", "Squeezer"),
        category = ProductCategory.Kitchen,
        rank = place + 1
    )
}

/** The products of [sampleOrders]. */
val sampleOrdered: Map<ProductId, Product> = (sampleShelf + sampleCatalog + sampleBought).associateBy { it.id }
    .filterKeys { id -> sampleOrders.any { order -> order.lines.any { it.id == id } } }
