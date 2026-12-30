package com.pantrixapp.raf.core.designsystem.words

/** What the parts the screens share say. */
interface ShopWords {
    /** A price. [amount] is the amount as a number is written in the language: 49.99 */
    fun price(amount: String): String

    /** The button at the start of a page's top that goes to the page before it, for a screen reader. */
    val back: String

    /** Takes one from how many are to be put in the cart, for a screen reader. */
    val oneLess: String

    val oneMore: String

    /** Opens the search. */
    val search: String

    /** Written where the search is typed, with some of what the shop has. */
    val searchHint: String

    /** The page behind the scenes where a presenter sets what goes wrong. */
    val stockroom: String

    val stockroomSet: String

    /** The two shelves of the shop. */
    val kitchen: String

    val home: String

    /** Why the shelf is an older one. "You see the shelf as it was last." follows it. */
    val offline: String

    val busy: String

    val olderShelf: String

    /** How many products a shelf has. [number] is the number. */
    fun products(count: Int, number: String): String
}

val shopWords = Localized<ShopWords>(EnShopWords, TrShopWords, ArShopWords)

private object EnShopWords : ShopWords {
    override fun price(amount: String): String = "\$$amount"

    override val back = "Back"
    override val oneLess = "One less"
    override val oneMore = "One more"
    override val search = "Search"
    override val searchHint = "Look for a pot, a lamp, a planter"
    override val stockroom = "Stockroom"
    override val stockroomSet = "Stockroom, something is set"
    override val kitchen = "Kitchen"
    override val home = "Home"
    override val offline = "No connection."
    override val busy = "The server is busy."
    override val olderShelf = "You see the shelf as it was last."

    override fun products(count: Int, number: String): String =
        if (count == 1) "$number product" else "$number products"
}

private object TrShopWords : ShopWords {
    override fun price(amount: String): String = "$amount \$"

    override val back = "Geri"
    override val oneLess = "Azalt"
    override val oneMore = "Artır"
    override val search = "Ara"
    override val searchHint = "Tencere, abajur, saksı ara"
    override val stockroom = "Depo"
    override val stockroomSet = "Depo, kurulu senaryo var"
    override val kitchen = "Mutfak"
    override val home = "Ev"
    override val offline = "Bağlantı yok."
    override val busy = "Sunucu şu an yoğun."
    override val olderShelf = "Rafın son hâlini görüyorsun."

    override fun products(count: Int, number: String): String = "$number ürün"
}

private object ArShopWords : ShopWords {
    override fun price(amount: String): String = "$amount \$"

    override val back = "رجوع"
    override val oneLess = "أقل"
    override val oneMore = "أكثر"
    override val search = "بحث"
    override val searchHint = "ابحث عن قدر أو أباجورة أو أصيص"
    override val stockroom = "المستودع"
    override val stockroomSet = "المستودع، هناك سيناريو مفعّل"
    override val kitchen = "المطبخ"
    override val home = "المنزل"
    override val offline = "لا يوجد اتصال."
    override val busy = "الخادم مشغول."
    override val olderShelf = "ترى آخر حالة للرف."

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
