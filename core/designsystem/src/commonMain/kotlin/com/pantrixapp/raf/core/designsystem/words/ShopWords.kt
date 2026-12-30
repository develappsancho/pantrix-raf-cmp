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

    /** What an order costs, over its parts. */
    val summary: String

    val shipping: String

    val total: String

    /** In the place of a price, where nothing is taken for bringing an order. */
    val free: String

    /** The fields of a card. */
    val cardNumber: String

    val cardExpiry: String

    /** What is wrong with what was written in a card's fields. [digits] is how many digits there have to be. */
    fun cardTooShort(digits: String): String

    /** [number] is a test card's number. */
    fun cardNoTest(number: String): String

    val cardTurnedDown: String

    /** The card's month is behind us. */
    val cardOver: String

    val cardNoMonth: String

    val cardCodeShort: String

    /** A day with its name: [weekday] and [month] are their names. */
    fun day(weekday: String, day: String, month: String): String

    /** What stands in an empty search field. */
    val searchAsk: String

    /** A place where products are on their way, for a screen reader. */
    val loading: String

    val soldOut: String

    /** A product in a list, for a screen reader: [rating] is `3.6`. */
    fun productSpoken(name: String, price: String, rating: String): String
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

    override val summary = "Summary"
    override val shipping = "Shipping"
    override val total = "Total"
    override val free = "Free"
    override val cardNumber = "Card number"
    override val cardExpiry = "Good until"

    override fun cardTooShort(digits: String): String = "It is too short: it has $digits digits"

    override fun cardNoTest(number: String): String = "Do not write a real card. A test card is $number"

    override val cardTurnedDown = "The bank turned this card down"
    override val cardOver = "It is over"
    override val cardNoMonth = "Write a month and a year"
    override val cardCodeShort = "It has three digits"

    override fun day(weekday: String, day: String, month: String): String = "$weekday, $month $day"

    override val searchAsk = "What are you looking for?"
    override val loading = "The products are loading"
    override val soldOut = "Sold out"

    override fun productSpoken(name: String, price: String, rating: String): String =
        "$name, $price, rated $rating out of 5"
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

    override val summary = "Özet"
    override val shipping = "Kargo"
    override val total = "Toplam"
    override val free = "Ücretsiz"
    override val cardNumber = "Kart numarası"
    override val cardExpiry = "Son kullanma"

    override fun cardTooShort(digits: String): String = "Numara eksik, $digits rakam olmalı"

    override fun cardNoTest(number: String): String = "Gerçek kart yazma. Test kartı: $number"

    override val cardTurnedDown = "Banka bu kartı onaylamadı"
    override val cardOver = "Tarihi geçmiş"
    override val cardNoMonth = "Ay ve yıl yaz"
    override val cardCodeShort = "Üç rakam olmalı"

    override fun day(weekday: String, day: String, month: String): String = "$day $month $weekday"

    override val searchAsk = "Ne arıyorsun?"
    override val loading = "Ürünler yükleniyor"
    override val soldOut = "Tükendi"

    override fun productSpoken(name: String, price: String, rating: String): String =
        "$name, $price, 5 üzerinden $rating puan"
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

    override val summary = "الملخص"
    override val shipping = "الشحن"
    override val total = "الإجمالي"
    override val free = "مجاني"
    override val cardNumber = "رقم البطاقة"
    override val cardExpiry = "تاريخ الانتهاء"

    override fun cardTooShort(digits: String): String = "الرقم ناقص، يجب أن يكون $digits رقمًا"

    override fun cardNoTest(number: String): String = "لا تكتب بطاقة حقيقية. بطاقة اختبار: $number"

    override val cardTurnedDown = "رفض البنك هذه البطاقة"
    override val cardOver = "انتهت صلاحيتها"
    override val cardNoMonth = "اكتب الشهر والسنة"
    override val cardCodeShort = "يتكون من ثلاثة أرقام"

    override fun day(weekday: String, day: String, month: String): String = "$weekday، $day $month"

    override val searchAsk = "عمّ تبحث؟"
    override val loading = "جارٍ تحميل المنتجات"
    override val soldOut = "نفدت الكمية"

    override fun productSpoken(name: String, price: String, rating: String): String =
        "$name، $price، التقييم $rating من 5"
}
