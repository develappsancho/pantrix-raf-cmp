package com.pantrixapp.raf.shell

import com.pantrixapp.raf.core.designsystem.words.Localized
import com.pantrixapp.raf.core.designsystem.words.arabicCount

/** What the app's frame says. */
internal interface AppWords {
    /** The app is called so in every language. */
    val name: String

    /** The places of the app, in its bar. */
    val discover: String

    val search: String

    val cart: String

    val orders: String

    val account: String

    /** The page behind the scenes where a presenter sets what goes wrong. */
    val stockroom: String

    /** Under the name of who is in the shop, at the foot of a wide window's places. */
    val sampleCustomer: String

    /** On a page that is not written yet. */
    val unwritten: String

    val toShop: String

    /** What is in the cart, on its item in the bar, for a screen reader. */
    fun products(count: Int, number: String): String
}

internal val appWords = Localized<AppWords>(EnAppWords, TrAppWords, ArAppWords)

private object EnAppWords : AppWords {
    override val name = "Raf"
    override val discover = "Discover"
    override val search = "Search"
    override val cart = "Cart"
    override val orders = "Orders"
    override val account = "Account"
    override val stockroom = "Stockroom"
    override val sampleCustomer = "Sample customer"
    override val unwritten = "This shelf is not up yet."
    override val toShop = "Back to the shop"

    override fun products(count: Int, number: String): String =
        if (count == 1) "$number product" else "$number products"
}

private object TrAppWords : AppWords {
    override val name = "Raf"
    override val discover = "Keşfet"
    override val search = "Ara"
    override val cart = "Sepet"
    override val orders = "Siparişler"
    override val account = "Hesap"
    override val stockroom = "Depo"
    override val sampleCustomer = "Örnek müşteri"
    override val unwritten = "Bu raf daha kurulmadı."
    override val toShop = "Mağazaya dön"

    override fun products(count: Int, number: String): String = "$number ürün"
}

private object ArAppWords : AppWords {
    override val name = "راف"
    override val discover = "اكتشف"
    override val search = "بحث"
    override val cart = "السلة"
    override val orders = "الطلبات"
    override val account = "الحساب"
    override val stockroom = "المستودع"
    override val sampleCustomer = "حساب تجريبي"
    override val unwritten = "لم يُركّب هذا الرف بعد."
    override val toShop = "العودة إلى المتجر"

    override fun products(count: Int, number: String): String = arabicCount(
        count,
        zero = "لا منتجات",
        one = "منتج واحد",
        two = "منتجان",
        few = "$number منتجات",
        many = "$number منتجًا",
        other = "$number منتج"
    )
}
